import org.junit.jupiter.api.Test;

/**
 * Проверяет фактическую передачу системных свойств
 * в JVM тестового проекта.
 */
class SystemPropertiesProbeTest {

    @Test
    void shouldReceiveSystemProperties() {
        System.out.println(
                "PROBE_STAND=" +
                        System.getProperty("stand", "absent")
        );

        System.out.println(
                "PROBE_TIMEOUT=" +
                        System.getProperty("ui.timeout", "absent")
        );
    }
}