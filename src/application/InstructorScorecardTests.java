package application;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

public class InstructorScorecardTests {

    @Nested
    class ScorecardParameterTests {
        @Test
        void testGettersAndSettersWithinBounds() {
            ScorecardParameter p = new ScorecardParameter("w1", 2.5, 0.0, 5.0);
            assertEquals("w1", p.getKey());
            assertEquals(2.5, p.getValue());
            assertEquals(0.0, p.getMin());
            assertEquals(5.0, p.getMax());

            // Set within bounds
            p.setValue(4.0);
            assertEquals(4.0, p.getValue());
        }

        @Test
        void testSetValueOutOfBoundsThrows() {
            ScorecardParameter p = new ScorecardParameter("w2", 1.0, 0.0, 3.0);
            IllegalArgumentException exLow = assertThrows(IllegalArgumentException.class, () -> p.setValue(-1.0));
            assertTrue(exLow.getMessage().contains("w2 out of range"));

            IllegalArgumentException exHigh = assertThrows(IllegalArgumentException.class, () -> p.setValue(4.0));
            assertTrue(exHigh.getMessage().contains("w2 out of range"));
        }
    }

    @Nested
    class InstructorReviewerMetricsTests {
        @Test
        void testGetMetricExistingAndMissing() {
            Map<String, Double> map = new HashMap<>();
            map.put("m1", 10.0);
            InstructorReviewerMetrics metrics = new InstructorReviewerMetrics(map);
            assertEquals(10.0, metrics.getMetric("m1"));
            assertEquals(0.0, metrics.getMetric("unknown"));
        }
    }

    @Nested
    class InstructorScorecardServiceTests {
        @Test
        void testDefaultParametersLoad() {
            InstructorScorecardService service = new InstructorScorecardService();
            List<ScorecardParameter> params = service.loadParameters();
            assertNotNull(params);
            assertFalse(params.isEmpty(), "Default params should not be empty");
            // Check defaults contain known key
            boolean found = params.stream().anyMatch(p -> p.getKey().equals("alice"));
            assertTrue(found, "Expected 'alice' in defaults");
        }

        @Test
        void testSaveAndLoadParametersReflectChanges() {
            InstructorScorecardService service = new InstructorScorecardService();
            List<ScorecardParameter> original = service.loadParameters();
            List<ScorecardParameter> updated = new ArrayList<>();
            for (ScorecardParameter p : original) {
                updated.add(new ScorecardParameter(p.getKey(), p.getMin(), p.getMin(), p.getMax()));
            }
            service.saveParameters(updated);

            List<ScorecardParameter> after = service.loadParameters();
            for (ScorecardParameter p : after) {
                assertEquals(p.getMin(), p.getValue(), 1e-6);
            }
        }

        @Test
        void testComputeScore() {
            InstructorScorecardService service = new InstructorScorecardService();
            // Override defaults
            List<ScorecardParameter> custom = Arrays.asList(
                new ScorecardParameter("a", 2.0, 0.0, 10.0),
                new ScorecardParameter("b", 3.0, 0.0, 10.0)
            );
            service.saveParameters(new ArrayList<>(custom));

            // Metrics: a=5, b=4
            Map<String, Double> map = new HashMap<>();
            map.put("a", 5.0);
            map.put("b", 4.0);
            InstructorReviewerMetrics metrics = new InstructorReviewerMetrics(map);

            double score = service.computeScore(metrics);
            // expected 2*5 + 3*4 = 10 + 12 = 22
            assertEquals(22.0, score, 1e-6);
        }
    }
}
