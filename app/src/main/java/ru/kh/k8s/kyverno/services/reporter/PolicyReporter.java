package ru.kh.k8s.kyverno.services.reporter;

import com.pulumi.Context;
import ru.kh.pulumi.kubernetes.helm.v3.Chart;
import ru.kh.pulumi.kubernetes.helm.v3.Release;

/**
 * Деплой Helm-чарта Policy Reporter.
 *
 * <p>Создаёт Helm-релиз {@code policy-reporter} на базе официального чарта
 * {@code policy-reporter/policy-reporter:3.9.0}
 * в неймспейсе {@code kyverno}.</p>
 *
 * <p>Включает UI-дашборд ({@code ui.enabled: true}) и Kyverno-плагин
 * ({@code plugin.kyverno.enabled: true}) для отображения BlockReports.</p>
 */
public class PolicyReporter {
    /** Предотвращает прямое создание экземпляра. */
    private PolicyReporter() {
    }

    /**
     * Создаёт новый билдер для развёртывания Policy Reporter.
     *
     * @return новый экземпляр {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Билдер для конфигурации и развёртывания Helm-релиза Policy Reporter.
     *
     * <p>Обязательный параметр: {@link #context(Context)}.</p>
     */
    public static final class Builder {
        /** Контекст Pulumi для доступа к конфигурации и логированию. */
        private Context context;

        /**
         * Устанавливает контекст Pulumi.
         *
         * @param context контекст выполнения Pulumi
         * @return этот билдер для цепочки вызовов
         */
        public Builder context(Context context) {
            this.context = context;
            return this;
        }

        /**
         * Создаёт Helm-релиз Policy Reporter.
         *
         * <p>Релиз использует чарт {@code policy-reporter/policy-reporter} версии {@code 3.9.0}
         * из проксирующего Helm-репозитория Nexus. Конфигурация чарта загружается
         * из {@code app/src/main/resources/policy-reporter/helm/values.yaml}.</p>
         *
         * @throws NullPointerException если {@link #context(Context)} не был вызван перед сборкой
         */
        public void build() {
            Release.builder()
                    .withName("policy-reporter")
                    .withNamespace("kyverno")
                    .withChart(
                            new Chart(
                                    "policy-reporter",
                                    "http://192.168.100.51:8081/repository/helm-proxy-policy-reporter-kyverno.github.io",
                                    "3.9.0"
                            )
                    )
                    .build();

            context.log().info("Policy Reporter Release ✅");
        }
    }
}
