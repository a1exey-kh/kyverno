package ru.kh.k8s.kyverno.policies;

import com.pulumi.Context;
import ru.kh.k8s.kyverno.policies.global.labels.RequireReleaseLabelPolicy;
import ru.kh.k8s.kyverno.policies.global.resources.RequireResourceLimitsPolicy;

/**
 * Агрегатор Kyverno-политик.
 *
 * <p>Оркестрирует деплой всех Kyverno-политик через Pulumi:
 * <ul>
 *   <li>{@code global/*} — {@code ClusterPolicy} для всего кластера</li>
 *   <li>{@code namespaced/*} — {@code Policy} для конкретных неймспейсов</li>
 * </ul>
 * Каждая политика реализована в отдельном классе
 * (например, {@link RequireReleaseLabelPolicy}) и вызывается отсюда.</p>
 *
 * <p>Использует билдеры {@code ClusterPolicy} и {@code ClusterPolicyRule}
 * из библиотеки {@code kubernetes-support}.</p>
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
         * Деплоит все Kyverno ClusterPolicy.
         *
         * @throws NullPointerException если {@link #context(Context)} не был вызван перед сборкой
         */
        public void build() {
            // Global policies (ClusterPolicy)

            // Labels
            RequireReleaseLabelPolicy.builder()
                    .context(context)
                    .build();

            // Resources
            RequireResourceLimitsPolicy.builder()
                    .context(context)
                    .build();

            // Namespaced policies (Policy) — добавить по мере необходимости

            context.log().info("Policies ✅");
        }
    }
}
