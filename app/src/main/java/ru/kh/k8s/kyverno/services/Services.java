package ru.kh.k8s.kyverno.services;

import com.pulumi.Context;
import ru.kh.k8s.kyverno.services.kyverno.Kyverno;
import ru.kh.k8s.kyverno.services.reporter.PolicyReporter;

/**
 * Оркестрирует деплой Helm-сервисов.
 *
 * <p>Агрегирует отдельные деплоеры Helm-релизов в единую точку входа.
 */
public class Services {

    private Services() {
    }

    /**
     * Создаёт новый билдер для развёртывания Helm-сервисов.
     *
     * @return новый экземпляр {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Билдер для конфигурации и развёртывания Helm-сервисов.
     *
     * <p>Обязательный параметр: {@link #context(Context)}.</p>
     */
    public static final class Builder {

        private Context context;

        public Builder context(Context context) {
            this.context = context;
            return this;
        }

        /**
         * Деплоит Helm-релизы Kyverno и Policy Reporter.
         *
         * @throws NullPointerException если {@link #context(Context)} не был вызван перед сборкой
         */
        public void build() {
            Kyverno.builder()
                    .context(context)
                    .build();

            PolicyReporter.builder()
                    .context(context)
                    .build();

            context.log().info("Services ✅");
        }
    }
}
