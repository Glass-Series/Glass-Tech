package net.glasslauncher.mods.glasstech.util;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class VecHelper {
    
    public static void rotateY(Vec3d vec3d, float angle) {
        float var2 = MathHelper.cos(angle);
        float var3 = MathHelper.sin(angle);
        double var4 = vec3d.x * (double)var2 + vec3d.z * (double)var3;
        double var6 = vec3d.y;
        double var8 = vec3d.z * (double)var2 - vec3d.x * (double)var3;
        vec3d.x = var4;
        vec3d.y = var6;
        vec3d.z = var8;
    }
}
