package net.mat0u5.lifeseries.client.compatibilities;

import net.mat0u5.lifeseries.client.features.abilities.AbilitiesClient;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import traben.entity_model_features.EMFAnimationApi;
import traben.entity_model_features.models.IEMFModel;

public class EMFCompatibility extends EMFAnimationApi.EMFAnimationHook {
	public static void register() throws Exception {
		EMFAnimationApi.registerAnimationHook(new EMFCompatibility());
	}

	@Override
	public boolean onAnimationStart(AnimationContext context, boolean isCancelledByHook) {
		return !isPosedModel(context) || !SummonClient.isBeingSummoned(AbilitiesClient.posedEntity);
	}

	@Override
	public void onAnimationEnd(AnimationContext context, boolean wasCancelledByHook) {
		if (wasCancelledByHook || !isPosedModel(context)) return;
		AbilitiesClient.poseModel(AbilitiesClient.posedModel, AbilitiesClient.posedEntity);
		AbilitiesClient.posedModel = null;
	}

	private static boolean isPosedModel(AnimationContext context) {
		return AbilitiesClient.posedModel instanceof IEMFModel model && model.emf$getEMFRootModel() == context.animatingModelRoot() && (Object) EMFAnimationApi.getCurrentEntity() == AbilitiesClient.posedEntity;
	}
}
