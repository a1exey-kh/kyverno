package ru.kh.k8s.kyverno;

import com.pulumi.Context;
import com.pulumi.Pulumi;
import ru.kh.k8s.kyverno.polices.PoliciesAggregator;
import ru.kh.k8s.kyverno.polices.labels.ReleasePolicy;
import ru.kh.k8s.kyverno.services.Kyverno;
import ru.kh.k8s.kyverno.services.PolicyReporter;

/**
 * Entry point for the Kyverno + Policy Reporter Pulumi deployment.
 *
 * <p>Orchestrates the deployment of two Helm releases and an audit policy:
 * <ol>
 *   <li>{@code Kyverno} — CNCF policy engine (admission controller, reports)</li>
 *   <li>{@code Policy Reporter} — policy reporting dashboard with optional Kyverno plugin</li>
 *   <li>{@code ReleasePolicy} — аудит-политика проверки переменной окружения {@code RELEASE}</li>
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
     *   <li>{@link ReleasePolicy} — Kyverno ClusterPolicy {@code require-release-env} (AUDIT)</li>
     * </ol>
     *
     * @param context the Pulumi context, injected by {@link Pulumi#run}
     */
    public static void stack(Context context) {
        Kyverno.builder()
                .context(context)
                .build();

        PolicyReporter.builder()
                .context(context)
                .build();

        PoliciesAggregator.builder()
                .context(context)
                .build();
    }
}
