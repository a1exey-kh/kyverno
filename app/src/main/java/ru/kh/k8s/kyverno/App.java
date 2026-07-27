package ru.kh.k8s.kyverno;

import com.pulumi.Context;
import com.pulumi.Pulumi;
import ru.kh.k8s.kyverno.policies.Policies;
import ru.kh.k8s.kyverno.services.Services;
import ru.kh.k8s.kyverno.services.kyverno.Kyverno;
import ru.kh.k8s.kyverno.services.reporter.PolicyReporter;

/**
 * Entry point for the Kyverno + Policy Reporter Pulumi deployment.
 *
 * <p>Orchestrates the deployment of two Helm releases and Kyverno policies:
 * <ol>
 *   <li>{@code Kyverno} — CNCF policy engine (admission controller, reports)</li>
 *   <li>{@code Policy Reporter} — policy reporting dashboard with optional Kyverno plugin</li>
 *   <li>{@code Policies} — global + namespaced Kyverno policies</li>
 * </ol>
 * All resources are deployed into the {@code kyverno} namespace.
 */
public class App {

    /**
     * Application entry point. Launches the Pulumi stack via {@link Pulumi#run}.
     */
    public static void main(String[] args) {
        Pulumi.run(App::stack);
    }

    /**
     * Defines the deployment stack.
     * <ol>
     *   <li>{@link Kyverno} — Helm release {@code kyverno} v3.8.2</li>
     *   <li>{@link PolicyReporter} — Helm release {@code policy-reporter} v3.9.0</li>
     *   <li>{@link Policies} — global + namespaced Kyverno policies</li>
     * </ol>
     *
     * @param context the Pulumi context, injected by {@link Pulumi#run}
     */
    public static void stack(Context context) {
        Services.builder()
                .context(context)
                .build();

        Policies.builder()
                .context(context)
                .build();
    }
}
