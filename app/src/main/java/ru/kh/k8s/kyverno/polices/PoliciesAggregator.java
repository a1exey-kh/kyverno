package ru.kh.k8s.kyverno.polices;

import com.pulumi.Context;
import ru.kh.k8s.kyverno.polices.labels.ReleasePolicy;

/**
 * Агрегатор Kyverno-политик.
 *
 * <p>Оркестрирует деплой всех Kyverno ClusterPolicy через Pulumi.
 * Каждая конкретная политика реализована в отдельном классе
 * (например, {@link ReleasePolicy}) и вызывается отсюда.</p>
 *
 * <p>Использует билдеры {@code ClusterPolicy} и {@code ClusterPolicyRule}
 * из библиотеки {@code kubernetes-support}.</p>
 */
public class PoliciesAggregator {

    /** Предотвращает прямое создание экземпляра. */
    private PoliciesAggregator() {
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
            ReleasePolicy.builder()
                    .context(context)
                    .build();

            context.log().info("Policies ✅");
        }
    }
}
