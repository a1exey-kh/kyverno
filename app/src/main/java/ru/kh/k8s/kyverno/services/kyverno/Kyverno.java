package ru.kh.k8s.kyverno.services.kyverno;

import com.pulumi.Context;
import ru.kh.pulumi.kubernetes.helm.v3.Chart;
import ru.kh.pulumi.kubernetes.helm.v3.Release;

/**
 * Деплой Helm-чарта Kyverno.
 *
 * <p>Создаёт Helm-релиз {@code kyverno} на базе официального чарта
 * {@code kyverno/kyverno:3.8.2} (приложение Kyverno {@code v1.18.2})
 * в неймспейсе {@code kyverno}.</p>
 *
 * <p>Деплоит контроллеры: Admission, Background, Cleanup, Reports, Reports Server.</p>
 */
public class Kyverno {
    /** Предотвращает прямое создание экземпляра. */
    private Kyverno() {
    }

    /**
     * Создаёт новый билдер для развёртывания Kyverno.
     *
     * @return новый экземпляр {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Билдер для конфигурации и развёртывания Helm-релиза Kyverno.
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
         * Создаёт Helm-релиз Kyverno.
         *
         * <p>Релиз использует чарт {@code kyverno/kyverno} версии {@code 3.8.2}
         * из проксирующего Helm-репозитория Nexus. Конфигурация чарта загружается
         * из {@code app/src/main/resources/kyverno/helm/values.yaml}.</p>
         *
         * @throws NullPointerException если {@link #context(Context)} не был вызван перед сборкой
         */
        public void build() {
            Release.builder()
                    .withName("kyverno")
                    .withNamespace("kyverno")
                    .withChart(
                            new Chart(
                                    "kyverno",
                                    "http://192.168.100.51:8081/repository/helm-proxy-kyverno-kyverno.github.io",
                                    "3.8.2"
                            )
                    )
                    .build();

            context.log().info("Kyverno Release ✅");
        }
    }
}
