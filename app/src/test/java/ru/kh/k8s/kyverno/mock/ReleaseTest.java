package ru.kh.k8s.kyverno.mock;

import com.pulumi.kubernetes.helm.v3.Release;
import com.pulumi.test.PulumiTest;
import com.pulumi.test.TestOptions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import ru.kh.k8s.kyverno.App;
import ru.kh.pulumi.test.PulumiTestSupport;
import ru.kh.pulumi.test.SimpleMocks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReleaseTest {

    @AfterEach
    void cleanup() {
        PulumiTest.cleanup();
    }

    @Test
    void createRelease_whenOk_thenCreated() {
        var result = PulumiTest
                .withMocks(new SimpleMocks())
                .withOptions(
                        TestOptions.builder()
                                .projectName("k8s.apps.kyverno")
                                .stackName("k8s01")
                                .preview(false)
                                .build()
                )
                .runTest(App::stack);

        var releases = PulumiTestSupport.filter(result.resources(), Release.class);

        assertEquals(2, releases.size());

        // Release #1: Kyverno
        var kyvernoRelease = releases.get(0);
        assertTrue(
                PulumiTest.extractValue(kyvernoRelease.urn()).contains("kyverno_kyverno_Release")
        );
        assertEquals(
                "kyverno",
                PulumiTestSupport.extractValue(kyvernoRelease.name())
        );
        assertEquals(
                "kyverno",
                PulumiTestSupport.extractValue(kyvernoRelease.namespace())
        );
        assertEquals(
                "http://192.168.100.51:8081/repository/helm-proxy-kyverno-kyverno.github.io",
                PulumiTestSupport.extractValue(
                        kyvernoRelease.repositoryOpts(),
                        opts -> opts.repo().stream(),
                        repo -> repo
                )
        );

        // Release #2: Policy Reporter
        var policyReporterRelease = releases.get(1);
        assertTrue(
                PulumiTest.extractValue(policyReporterRelease.urn()).contains("kyverno_policy-reporter_Release")
        );
        assertEquals(
                "policy-reporter",
                PulumiTestSupport.extractValue(policyReporterRelease.name())
        );
        assertEquals(
                "kyverno",
                PulumiTestSupport.extractValue(policyReporterRelease.namespace())
        );
        assertEquals(
                "http://192.168.100.51:8081/repository/helm-proxy-policy-reporter-kyverno.github.io",
                PulumiTestSupport.extractValue(
                        policyReporterRelease.repositoryOpts(),
                        opts -> opts.repo().stream(),
                        repo -> repo
                )
        );
    }
}
