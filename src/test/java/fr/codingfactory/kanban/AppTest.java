package fr.codingfactory.kanban;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class AppTest {
    @Test
    void appHasAGreeting() {
        DemoTP1 classUnderTest = new DemoTP1();
        assertNotNull(classUnderTest);
    }
}
