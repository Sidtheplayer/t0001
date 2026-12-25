package sid.base.client.photon.data.model;

import com.lowdragmc.photon.client.gameobject.emitter.data.model.PhotonMesh;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector4f;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.VertexBuilder;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.WearableItemLayer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import java.util.ArrayList;
import java.util.List;

public class EFPhotonMeshUtil {

    public static List<SkinnedMesh> collectMeshes(LivingEntityPatch<?> patch, SkinnedMesh body) {
        List<SkinnedMesh> meshes = new ArrayList<>();
        meshes.add(body);
        for (ItemStack stack : patch.getOriginal().getArmorSlots()) {
            if (!(stack.getItem() instanceof ArmorItem)) continue;
            SkinnedMesh armor = WearableItemLayer.getCachedModel(stack.getItem());
            if (armor != null) meshes.add(armor);
        }
        return meshes;
    }


    public static int skinInto(float[] out, int offset, SkinnedMesh mesh, Armature armature,
                               OpenMatrix4f[] rawPoses, OpenMatrix4f[] scratch, float yOffset) {
        Vector4f pos = new Vector4f();
        Vector3f norm = new Vector3f();

        for (SkinnedMesh.SkinnedMeshPart part : mesh.getAllParts()) {
            if (part.isHidden()) continue;
            OpenMatrix4f transform = part.getVanillaPartTransform();
            for (int i = 0; i < rawPoses.length; i++) {
                scratch[i].load(rawPoses[i]);
                scratch[i].mulBack(armature.searchJointById(i).getToOrigin());
                if (transform != null) scratch[i].mulBack(transform);
            }
            List<VertexBuilder> verts = part.getVertices();
            for (int i = 0; i + 2 < verts.size(); i += 3) {
                offset = writeCorner(out, offset, mesh, verts.get(i),     scratch, pos, norm, yOffset);
                offset = writeCorner(out, offset, mesh, verts.get(i + 1), scratch, pos, norm, yOffset);
                offset = writeCorner(out, offset, mesh, verts.get(i + 2), scratch, pos, norm, yOffset);
            }
        }
        return offset;
    }

    private static int writeCorner(float[] out, int o, SkinnedMesh mesh, VertexBuilder vi,
                                   OpenMatrix4f[] poses, Vector4f pos, Vector3f norm, float yOffset) {
        mesh.getVertexPosition(vi.position, pos, poses);
        mesh.getVertexNormal(vi.position, vi.normal, norm, poses);
        out[o]     = pos.x;
        out[o + 1] = pos.y + yOffset;
        out[o + 2] = pos.z;
        out[o + 3] = norm.x;
        out[o + 4] = norm.y;
        out[o + 5] = norm.z;
        return o + 6;
    }




    public static PhotonMesh bakeMeshes(List<SkinnedMesh> meshes, Armature armature,
                                        OpenMatrix4f[] poses, float yOffset) {
        PhotonMesh.Builder builder = new PhotonMesh.Builder();
        for (SkinnedMesh mesh : meshes) bakeMeshInto(builder, mesh, armature, poses, yOffset);
        return builder.build();
    }



    public static void bakeMeshInto(PhotonMesh.Builder builder, SkinnedMesh mesh, Armature armature,
                                    OpenMatrix4f[] rawPoses, float yOffset) {
        OpenMatrix4f[] combined = OpenMatrix4f.allocateMatrixArray(rawPoses.length);
        Vector4f pos = new Vector4f();
        Vector3f norm = new Vector3f();

        for (SkinnedMesh.SkinnedMeshPart part : mesh.getAllParts()) {
            if (part.isHidden()) continue;
            OpenMatrix4f transform = part.getVanillaPartTransform();
            for (int i = 0; i < rawPoses.length; i++) {
                combined[i].load(rawPoses[i]);
                combined[i].mulBack(armature.searchJointById(i).getToOrigin());
                if (transform != null) combined[i].mulBack(transform);
            }
            List<VertexBuilder> verts = part.getVertices();
            for (int i = 0; i + 2 < verts.size(); i += 3) {
                float[] a = vertexFloats(mesh, verts.get(i),     combined, pos, norm, yOffset);
                float[] b = vertexFloats(mesh, verts.get(i + 1), combined, pos, norm, yOffset);
                float[] c = vertexFloats(mesh, verts.get(i + 2), combined, pos, norm, yOffset);
                builder.triangle(a, b, c);
            }
        }
    }

    private static float[] vertexFloats(SkinnedMesh mesh, VertexBuilder vi, OpenMatrix4f[] poses,
                                        Vector4f posScratch, Vector3f normScratch, float yOffset) {
        mesh.getVertexPosition(vi.position, posScratch, poses);
        mesh.getVertexNormal(vi.position, vi.normal, normScratch, poses);
        float[] uvs = mesh.uvs();
        return new float[] {
                posScratch.x, posScratch.y + yOffset, posScratch.z,
                uvs[vi.uv * 2], uvs[vi.uv * 2 + 1],
                normScratch.x, normScratch.y, normScratch.z
        };
    }

//    private static OpenMatrix4f[] combineWithOrigin(Armature armature, OpenMatrix4f[] poses) {
//        OpenMatrix4f[] combined = OpenMatrix4f.allocateMatrixArray(poses.length);
//        for (int i = 0; i < poses.length; i++) {
//            combined[i].load(poses[i]);
//            combined[i].mulBack(armature.searchJointById(i).getToOrigin());
//        }
//        return combined;
//    }




}
