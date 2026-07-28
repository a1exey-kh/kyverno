package ru.kh.k8s.kyverno.policies;

import com.pulumi.Context;
import ru.kh.k8s.kyverno.policies.global.labels.RequireReleaseLabelPolicy;
import ru.kh.k8s.kyverno.policies.global.resources.RequireResourceLimitsPolicy;

/**
 * Оркестрирует деплой Kyverno-политик.
 *
 * <p>Агрегирует отдельные деплоеры политик в единую точку входа.
 */
public class Policies {

    /** Предотвращает прямое создание экземпляра. */
    private Policies() {
    }

    /**
     * Создаёт новый билдер для развёртывания Kyverno-политик.
     *
     * @return новый экземпляр {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Билдер для конфигурации и развёртывания Kyverno-политик.
     *
     * <p>Обязательный параметр: {@link #context(Context)}.</p>
     */
    public static final class Builder {

        /** Контекст Pulumi для логирования. */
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
         * Деплоит все Kyverno-политики.
         *
         * @throws NullPointerException если {@link #context(Context)} не был вызван перед сборкой
         */
        public void build() {

            RequireReleaseLabelPolicy.builder()
                    .context(context)
                    .build();

            RequireResourceLimitsPolicy.builder()
                    .context(context)
                    .build();

            context.log().info("Policies ✅");
        }
    }
}
