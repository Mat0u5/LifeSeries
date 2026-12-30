package net.mat0u5.lifeseries.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if = 1.21
//import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class MaterializingVertexConsumer extends SheetedDecalTextureGenerator {
	private static final float FEET = 1.5F;
	private static final float HEIGHT = 2;
	private static final float EDGE = 0.5F;
	private static final float FLIGHT = 0.5F;
	private static final Vector3f CLOUD = new Vector3f(-1.1F, -0.3F, 0);
	private static final float CLOUD_SIZE = 0.8F;
	private static final float FLYING_PIXEL_SIZE = 0.6F;

	private final VertexConsumer vertexConsumer;
	private final Matrix4f fromModel;
	private final Matrix4f toModel;
	private final float visibleHeight;
	private final float[][] corners = new float[4][];
	private int corner;

	public MaterializingVertexConsumer(VertexConsumer vertexConsumer, PoseStack.Pose pose, float progress) {
		//? if <= 1.20.3 {
		/*super(vertexConsumer, pose.pose(), pose.normal(), 1);
		*///?} else {
		super(vertexConsumer, pose, 1);
		//?}
		this.vertexConsumer = vertexConsumer;
		this.fromModel = new Matrix4f(pose.pose());
		this.toModel = new Matrix4f(fromModel).invert();
		this.visibleHeight = progress * (HEIGHT + EDGE + FLIGHT);
	}

	@Override
	//? if <= 1.20.5 {
	/*public void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
	*///?} else {
	public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
	//?}
		corners[corner++] = new float[]{x, y, z, u, v};
		if (corner < 4) return;
		corner = 0;
		int columns = getPixelsBetween(corners[0], corners[1]);
		int rows = getPixelsBetween(corners[1], corners[2]);
		for (int column = 0; column < columns; column++) {
			for (int row = 0; row < rows; row++) {
				float[] center = getPointAt((column+0.5F) / columns, (row + 0.5F)/rows);
				float flight = (visibleHeight - FEET + transformModelPos(center).y - random(center, 0) * EDGE) / FLIGHT;
				if (flight <= 0) continue;
				boolean flying = flight < 1;
				float size = flying ? FLYING_PIXEL_SIZE : 1;
				Vector3f offset = flying ? cloudPos(center).sub(center[0], center[1], center[2]).mul(1 - flight * flight) : new Vector3f();
				for (int i = 0; i < 4; i++) {
					float[] point = getPointAt((float) (column + (i == 1 || i == 2 ? 1 : 0)) / columns, (float) (row + i / 2) / rows);
					for (int axis = 0; axis < 3; axis++) {
						point[axis] = Mth.lerp(size, center[axis], point[axis]) + offset.get(axis);
					}
					//? if <= 1.20.5 {
					/*vertexConsumer.vertex(point[0], point[1], point[2], red, green, blue, alpha, point[3], point[4], overlay, light, normalX, normalY, normalZ);
					*///?} else {
					vertexConsumer.addVertex(point[0], point[1], point[2], color, point[3], point[4], overlay, light, normalX, normalY, normalZ);
					//?}
				}
			}
		}
	}

	public boolean canUseIntrinsics() {
		return false;
	}

	public boolean sodium$canUseIntrinsics() {
		return false;
	}

	//? if = 1.21 {
	/*public boolean sodium$canUseIntrinsics(VertexFormat format) {
		return false;
	}
	*///?}

	private Vector3f cloudPos(float[] point) {
		Vector3f scatter = new Vector3f(random(point, 1), random(point, 2), random(point, 3)).sub(0.5F, 0.5F, 0.5F).mul(CLOUD_SIZE);
		return fromModel.transformPosition(scatter.add(CLOUD));
	}

	private static float random(float[] point, int seed) {
		double random = Math.sin(point[3] * 1271.1 + point[4] * 3117.7 + seed * 74.7) * 43758.5453;
		return (float) (random - Math.floor(random));
	}

	private int getPixelsBetween(float[] from, float[] to) {
		return Math.max(1, Math.round(transformModelPos(from).distance(transformModelPos(to)) * 16));
	}

	private Vector3f transformModelPos(float[] point) {
		return toModel.transformPosition(point[0], point[1], point[2], new Vector3f());
	}

	private float[] getPointAt(float right, float down) {
		float[] point = new float[5];
		for (int i = 0; i < point.length; i++) {
			point[i] = Mth.lerp(down, Mth.lerp(right, corners[0][i], corners[1][i]), Mth.lerp(right, corners[3][i], corners[2][i]));
		}
		return point;
	}
}
