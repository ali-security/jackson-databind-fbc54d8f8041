package com.mchange.v2.c3p0;

// Stand-in for 3rd party gadget type of [databind#1737] (not on test classpath):
// must be blocked before it gets instantiated
public class WrapperConnectionPoolDataSource {
    public WrapperConnectionPoolDataSource(String s) {
        throw new Error("Wrong!");
    }
}
