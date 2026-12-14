package org.springframework.beans.factory.config;

// Stand-in for 3rd party gadget type of [databind#1737] (not on test classpath):
// must be blocked before it gets instantiated
public class PropertyPathFactoryBean {
    public PropertyPathFactoryBean(String s) {
        throw new Error("Wrong!");
    }
}
