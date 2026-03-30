package io.github.pdfa3scribe.impl.models;

import lombok.Data;

@Data
public class Offset
{
    private float x;
    private float y;

    public Offset(float x, float y)
    {
        this.x = x;
        this.y = y;
    }
}