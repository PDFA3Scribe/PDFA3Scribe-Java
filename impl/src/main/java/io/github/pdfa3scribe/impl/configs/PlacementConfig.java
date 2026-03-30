package io.github.pdfa3scribe.impl.configs;

import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;
import io.github.pdfa3scribe.api.enums.BlockAlignment.BlockAlignmentX;
import io.github.pdfa3scribe.api.enums.BlockAlignment.BlockAlignmentY;
import io.github.pdfa3scribe.api.enums.FontStyle;
import io.github.pdfa3scribe.api.enums.Position;
import io.github.pdfa3scribe.api.enums.TextPaddingDirection;
import io.github.pdfa3scribe.impl.models.BarcodeDrawingData;
import io.github.pdfa3scribe.impl.models.BlockLayout;
import io.github.pdfa3scribe.impl.models.QRCodeDrawingData;
import io.github.pdfa3scribe.impl.models.TextPadding;
import io.github.pdfa3scribe.impl.utils.EnumUtils;
import io.github.pdfa3scribe.impl.utils.ValueResolver;
import io.github.pdfa3scribe.impl.utils.YamlWithJsonPath;

public class PlacementConfig implements PDFConfig
{
    private YamlWithJsonPath config;
    private final ValueResolver resolver;
    private String placementConfigRoot;
    private static final BlockAlignmentX DEFAULT_BLOCK_ALIGN_X = BlockAlignmentX.LEFT;
    private static final BlockAlignmentY DEFAULT_BLOCK_ALIGN_Y = BlockAlignmentY.TOP;

    public PlacementConfig(byte[] yamlConfigBytes, String placementConfigRoot, Map<String, String> dataMap) throws Exception {
        try {
            if (yamlConfigBytes == null || yamlConfigBytes.length == 0) {
                throw new IllegalArgumentException("YAML configuration bytes cannot be null or empty.");
            }
            this.placementConfigRoot = placementConfigRoot;
            this.config = new YamlWithJsonPath(yamlConfigBytes);
            this.resolver = new ValueResolver(config, dataMap);
        } catch (Exception e) {
            throw new Exception("Error loading properties file: " + e.getMessage(), e);
        }
    }

    public <I> Optional<Float> getPos(I identifier, Position position)
    {
        return getValue(constructPath(identifier, "." + position.name().toLowerCase()), Float.class);
    }

    public <I> boolean isPosExists(I identifier) {
        return contains(constructPath(identifier, "." + Position.X.name().toLowerCase())) &&
               contains(constructPath(identifier, "." + Position.Y.name().toLowerCase()));
    }

    public <I> Optional<Float> getX(I identifier) {
        return getPos(identifier, Position.X);
    }

    public <I> Optional<Float> getY(I identifier) {
        return getPos(identifier, Position.Y);
    }

    public <I> Optional<FontStyle> getFontStyle(I identifier)
    {
        return getValue(constructPath(identifier, ".fontStyle"), String.class)
                .map(String::toUpperCase)
                .filter(style -> EnumUtils.isValidEnum(FontStyle.class, style))
                .map(FontStyle::fromString);
    }

    public <I> Optional<Float> getFontSize(I identifier)
    {
        return getValue(constructPath(identifier, ".fontSize"), Float.class);
    }

    public <I> boolean isBlockLayout(I identifier) {
        return contains(constructPath(identifier, ".block"));
    }

    public <I> Optional<BlockLayout> getBlockLayout(I identifier) {
        if (!isBlockLayout(identifier)) return Optional.empty();
        return Optional.of(parseBlockLayout(constructPath(identifier, ".block")));
    }

    private BlockLayout parseBlockLayout(String path) {
        BlockLayout block = new BlockLayout();
        getValue(path + ".x", Float.class).ifPresent(block::setX);
        getValue(path + ".y", Float.class).ifPresent(block::setY);
        getValue(path + ".width", Float.class).ifPresent(block::setWidth);
        getValue(path + ".height", Float.class).ifPresent(block::setHeight);

        parseAlignmentX(getValue(path + ".alignX", String.class)).ifPresent(block::setAlignX);
        parseAlignmentY(getValue(path + ".alignY", String.class)).ifPresent(block::setAlignY);

        getValue(path + ".padding", new TypeReference<Map<String, Float>>() {})
                .ifPresent(padding -> applyPadding(block.getPadding(), padding));

        return block;
    }

    private Optional<BlockAlignmentX> parseAlignmentX(Optional<String> value) {
        return value.map(String::toUpperCase)
                .filter(v -> EnumUtils.isValidEnum(BlockAlignmentX.class, v))
                .map(BlockAlignmentX::valueOf)
                .or(() -> Optional.of(DEFAULT_BLOCK_ALIGN_X));
    }

    private Optional<BlockAlignmentY> parseAlignmentY(Optional<String> value) {
        return value.map(String::toUpperCase)
                .filter(v -> EnumUtils.isValidEnum(BlockAlignmentY.class, v))
                .map(BlockAlignmentY::valueOf)
                .or(() -> Optional.of(DEFAULT_BLOCK_ALIGN_Y));
    }

    private void applyPadding(Map<String, Float> blockPadding, Map<String, Float> padding) {
        float xPad = padding.getOrDefault("x", 0f);
        float yPad = padding.getOrDefault("y", 0f);
        blockPadding.replace("left", padding.getOrDefault("left", xPad));
        blockPadding.replace("right", padding.getOrDefault("right", xPad));
        blockPadding.replace("top", padding.getOrDefault("top", yPad));
        blockPadding.replace("bottom", padding.getOrDefault("bottom", yPad));
    }

    public <I> Optional<String> getDateFormat(I identifier)
    {
        return getValue(constructPath(identifier, ".dateFormat"), String.class);
    }

    public <I> Optional<Integer> getFloatingPoint(I identifier)
    {
        return getValue(constructPath(identifier, ".floatingPoint"), Integer.class);
    }

    public <I> Optional<Boolean> getShowAsPercentage(I identifier)
    {
        return getValue(constructPath(identifier, ".showAsPercentage"), Boolean.class);
    }

    public <I> Optional<TextPadding> getTextPadding(I identifier)
    {
        if (!contains(constructPath(identifier, ".textPadding")))
        {
            return Optional.empty();
        }
    
        TextPadding textPadding = new TextPadding();
        getValue(constructPath(identifier, ".textPadding.length"), Integer.class).ifPresent(textPadding::setLength);
        getValue(constructPath(identifier, ".textPadding.direction"), String.class)
                .map(String::toUpperCase)
                .filter(direction -> EnumUtils.isValidEnum(TextPaddingDirection.class, direction))
                .map(TextPaddingDirection::valueOf)
                .ifPresent(textPadding::setDirection);
        getValue(constructPath(identifier, ".textPadding.fillWith"), String.class)
                .map(fillWith -> fillWith.charAt(0))
                .ifPresent(textPadding::setFillWith);
        return Optional.of(textPadding);
    }

    public <I> float getTextRotation(I identifier)
    {
        return getValue(constructPath(identifier, ".textRotation"), Float.class).orElse(0f);
    }

    public <I> QRCodeDrawingData getQRCodeDrawingData(I identifier)
    {
        if (!contains(constructPath(identifier, ".drawQRCode"))) {
            return null;
        }

        QRCodeDrawingData qrCodeDrawingData = new QRCodeDrawingData();
        getValue(constructPath(identifier, ".drawQRCode.x"), Float.class).ifPresent(qrCodeDrawingData::setX);
        getValue(constructPath(identifier, ".drawQRCode.y"), Float.class).ifPresent(qrCodeDrawingData::setY);
        getValue(constructPath(identifier, ".drawQRCode.width"), Float.class).ifPresent(qrCodeDrawingData::setWidth);
        getValue(constructPath(identifier, ".drawQRCode.height"), Float.class).ifPresent(qrCodeDrawingData::setHeight);
        return qrCodeDrawingData;
    } 
    
    public <I> BarcodeDrawingData getBarcodeDrawingData(I identifier)
    {
        if (!contains(constructPath(identifier, ".drawBarcode"))) {
            return null;
        }
        BarcodeDrawingData barcodeDrawingData = new BarcodeDrawingData();
        getValue(constructPath(identifier, ".drawBarcode.x"), Float.class).ifPresent(barcodeDrawingData::setX);
        getValue(constructPath(identifier, ".drawBarcode.y"), Float.class).ifPresent(barcodeDrawingData::setY);
        getValue(constructPath(identifier, ".drawBarcode.width"), Float.class).ifPresent(barcodeDrawingData::setWidth);
        getValue(constructPath(identifier, ".drawBarcode.height"), Float.class).ifPresent(barcodeDrawingData::setHeight);
        return barcodeDrawingData;
    }

    public <I> boolean isConfigFounded(I identifier) {
        return !config.getValue(constructPath(identifier, ""), Object.class).isEmpty();
    }

    protected <I> String constructPath(I identifier, String pathSuffix) {
        if (identifier instanceof String)
        {
            return placementConfigRoot + "." + identifier + pathSuffix;
        }
        else if (identifier instanceof Integer)
        {
            return placementConfigRoot + "[" + identifier + "]" + pathSuffix;
        }
        throw new IllegalArgumentException("Unsupported identifier type: " + identifier.getClass().getName());
    }

    @Override
    public <T> Optional<T> getValue(String path, Class<T> clazz) {
        return resolver.resolveDynamicValue(path, clazz);
    }
    
    @Override
    public <T> Optional<T> getValue(String path, TypeReference<T> type) {
        return resolver.resolveDynamicValue(path, type);
    }

    @Override
    public boolean contains(String path) {
        return config.containsValueOf(path);
    }

    @Override
    public String toString() {
        return placementConfigRoot + ": " + config.toStringFrom(placementConfigRoot);
    }

    public boolean hasConfigs() {
        return config != null;
    }

    public YamlWithJsonPath getConfig() {
        return config;
    }
}
