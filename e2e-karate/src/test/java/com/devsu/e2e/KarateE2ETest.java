package com.devsu.e2e;

import com.intuit.karate.junit5.Karate;

class KarateE2ETest {
    @Karate.Test
    Karate runEndToEndFlows() {
        return Karate.run("classpath:features");
    }
}
