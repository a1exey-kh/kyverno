package ru.kh.k8s.kyverno.policies.global.labels;

import com.pulumi.Context;
import ru.kh.pulumi.kubernetes.kyverno.v1.ClusterPolicy;
import ru.kh.pulumi.kubernetes.kyverno.v1.ClusterPolicyRule;

import java.util.Map;

import static ru.kh.pulumi.kubernetes.kyverno.v1.types.ValidationFailureAction.AUDIT;

/**
 * Требует наличия метки {@code release} у всех Pod'ов.
 *
 * <p>Только аудит: нарушения логируются, но не блокируют создание ресурсов.
 */
public class RequireReleaseLabelPolicy {

    /** Предотвращает прямое создание экземпляра. */
    private RequireReleaseLabelPolicy() {
    }

    /**
     * Создаёт новый билдер для развёртывания RequireReleaseLabelPolicy.
     *
     * @return новый экземпляр {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Билдер для конфигурации и развёртывания Kyverno ClusterPolicy
     * проверки метки {@code release}.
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
         * Деплоит политику как Kyverno ClusterPolicy.
         */
        public void build() {
            ClusterPolicy.builder()
                    .withName("policy-labels--pod--release")
                    .withValidationFailureAction(AUDIT)
                    .withRule(
                            ClusterPolicyRule.builder()
                                    .withName("label--release")
                                    .withMatchKind("Pod")
                                    .withExcludeNamespaces(
                                            "kube-system"
                                    )
                                    .withValidateMessage(
                                            "Метка 'release' обязательна для всех Pod'ов."
                                    )
                                    .withValidatePattern(validatePattern())
                                    .build()
                    )
                    .build();

            context.log().info("ReleasePolicy ✅");
        }

        private static Map<String, Object> validatePattern() {
            return Map.of(
                    "metadata", Map.of(
                            "labels", Map.of("release", "?*")
                    )
            );
        }
    }
}
