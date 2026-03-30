package io.github.pdfa3scribe.impl;

import java.io.IOException;

import io.github.pdfa3scribe.api.A3ComplianceUtil;
import io.github.pdfa3scribe.api.A3ComplianceUtilFactory;

public class A3ComplianceUtilFactoryImpl implements A3ComplianceUtilFactory
{
    @Override
    public A3ComplianceUtil createInstance() throws IOException {
        return new A3ComplianceUtilImpl();
    }
}
    
    