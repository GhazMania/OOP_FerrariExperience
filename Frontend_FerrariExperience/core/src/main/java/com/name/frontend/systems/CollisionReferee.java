package com.name.frontend.systems;

import com.name.frontend.object.Car;
import com.name.frontend.object.Entity;

import java.util.List;

public class CollisionReferee {
    public boolean areColliding(Car first, Car second) {
        return first.getCollisionHitbox().overlaps(second.getCollisionHitbox());
    }

    public void destroyCollidingEntities(List<Entity> entities) {
        for (int i = 0; i < entities.size(); i++) {
            Entity first = entities.get(i);
            if (first.isDestroyed()) continue;
            for (int j = i + 1; j < entities.size(); j++) {
                Entity second = entities.get(j);
                if (!second.isDestroyed() && areColliding(first, second)) {
                    first.destroy();
                    second.destroy();
                    break;
                }
            }
        }
    }
}
