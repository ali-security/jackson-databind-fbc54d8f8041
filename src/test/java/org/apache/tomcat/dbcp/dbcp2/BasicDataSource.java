package org.apache.tomcat.dbcp.dbcp2;

// Stand-in for 3rd party gadget type of [databind#1855] (not on test classpath):
// must be blocked before it gets instantiated
public class BasicDataSource {
    public BasicDataSource(String s) {
        throw new Error("Wrong!");
    }
}
