package ru.kh.k8s.kyverno;

import com.pulumi.Context;
import com.pulumi.Pulumi;
import ru.kh.k8s.kyverno.policies.Policies;
import ru.kh.k8s.kyverno.services.Services;
import ru.kh.k8s.kyverno.services.kyverno.Kyverno;
import ru.kh.k8s.kyverno.services.reporter.PolicyReporter;

/**
 * Точка входа Pulumi-деплоя.
 *
 * <p>Разворачивает Kyverno, Policy Reporter и Kyverno-политики в кластере.
 */
public class App {

    /**
     * Application entry point. Launches the Pulumi stack via {@link Pulumi#run}.
     */
    public static void main(String[] args) {
        Pulumi.run(App::stack);
    }

    /**
     * Определение Pulumi-стека.
     *
     * <p>Разворачивает Helm-сервисы и Kyverno-политики.
     *
     * @param context контекст Pulumi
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
