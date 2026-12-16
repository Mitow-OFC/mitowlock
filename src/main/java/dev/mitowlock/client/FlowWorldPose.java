package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;

/** Keep world-space placement independent of the late color composite. */
final class FlowWorldPose {
    private final PoseStack view = new PoseStack();
    private boolean ready;
    private int tick;

    PoseStack forComposite(RenderLevelStageEvent event) {
        Stage stage = event.getStage();
        // Forge 1.20.1 passes the projection stack to AFTER_LEVEL. Copy the
        // actual view while rendering the world, before that stack is reused.
        // The entity stage also covers renderers that skip the particle pass.
        if (stage == Stage.AFTER_ENTITIES || stage == Stage.AFTER_PARTICLES) {
            PoseStack.Pose world = event.getPoseStack().last();
            view.last().pose().set(world.pose());
            view.last().normal().set(world.normal());
            tick = event.getRenderTick();
            ready = true;
        } else if (stage == Stage.AFTER_LEVEL) {
            // Consume once, even if several frames share the same game tick.
            boolean current = ready && tick == event.getRenderTick();
            ready = false;
            return current ? view : null;
        }
        return null;
    }
}
