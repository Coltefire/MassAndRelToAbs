package net.ctfm.massandreltoabs;

import net.ctfm.massandreltoabs.entity.AbstractMassEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.GAME, modid = "massandreltoabs")
public class GravitySimulator {

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server == null) return;

        for (ServerLevel level : server.getAllLevels()) {
            List<AbstractMassEntity> entities = new ArrayList<>();
            for (Entity e : level.getEntities().getAll()) {
                if (e instanceof AbstractMassEntity && ((AbstractMassEntity) e).isGravityEnabled()) {
                    entities.add((AbstractMassEntity) e);
                }
            }
            if (entities.size() < 2) continue;

            for (AbstractMassEntity e : entities) {
                e.clearForces();
            }

            for (int i = 0; i < entities.size(); i++) {
                AbstractMassEntity a = entities.get(i);
                for (int j = i + 1; j < entities.size(); j++) {
                    AbstractMassEntity b = entities.get(j);
                    applyGravityBetween(a, b);
                }
            }
        }
    }

    private static void applyGravityBetween(AbstractMassEntity a, AbstractMassEntity b) {
        Vec3 delta = b.position().subtract(a.position());
        double distSq = delta.lengthSqr();
        double minDistSq = AbstractMassEntity.MIN_DIST_SQ;
        if (distSq < minDistSq) distSq = minDistSq;

        double forceMag = AbstractMassEntity.G * a.getMass() * b.getMass() / distSq;
        if (forceMag == 0) return;

        Vec3 forceOnA = delta.normalize().scale(forceMag);
        a.addForce(forceOnA);
        b.addForce(forceOnA.scale(-1));
    }
}