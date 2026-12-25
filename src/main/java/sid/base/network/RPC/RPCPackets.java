package sid.base.network.RPC;

import com.lowdragmc.lowdraglib2.networking.rpc.RPCPacket;
import com.lowdragmc.lowdraglib2.syncdata.rpc.RPCSender;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import sid.base.events.QuickTimeEventHandle;
import sid.base.network.ClientSideDelegations;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

import java.util.Objects;
import java.util.UUID;

import static sid.base.utils.VideoRendererUtil.SendVideoToPlayer;

public class RPCPackets {

    //Packet String Constants as Ids
    public static final String RLMBIP = "gske2o34sgsbb6kklmaof43457s";

    public static final String SendTexturedAfterImage_id = "sendtexturedafterimaget0001";
    public static final String SendAfterImage_id = "sendafterimaget0001";


    public static final String playCamAnim = "xk3d5731super";
    public static final String destroyLocalFX = "nuclear_karate";
    public static final String handleKunaiTp = "minato_type_shit";
    public static final String handleQuickTime = "quicktime_handling_broski";
    public static final String sendQuickTimeRequest = "TimeTOLockIn", sendBypassedChatMessage = "bypassingchatmessagrrr";


    //CLIENT BOUND
    @RPCPacket(SendTexturedAfterImage_id)
    public static void sendTexAftrImage(int entityId){
        PacketDelegations.setSendTexturedAfterImage(entityId);
    }

    @RPCPacket(SendAfterImage_id)
    public static void sendAftrImage(int entityId){
        PacketDelegations.triggerAfterImage(entityId);
    }

    @RPCPacket(sendQuickTimeRequest)
    public static void setSendQuickTimeRequest(int KeyMapCode, Float Time, String QuickTimeContext){
        ClientSideDelegations.addQuickTime(KeyMapCode, Time, QuickTimeContext);
    }

    /**
     * Play a video fullscreen for a specific target entity
     * Video will play when this entity is the local player
     *
     * @param videoLocation ResourceLocation format: "modid:video/filename.mp4"
     * @param PlayerId The entityID this video is for (usually the player who triggered it)
     * @param speed Video playback speed (0.1 to 3.0, normal = 1.0)
     */
    @RPCPacket(SendVideoToPlayer) //NOTE TO SELF: RPCPackets only support parameters listed in https://low-drag-mc.github.io/LowDragMC-Doc/ldlib2/sync/types_support/
    public static void startVideoOnPlayer(String videoLocation, int PlayerId, float speed){
        PacketDelegations.startVidOnClient(videoLocation,PlayerId,speed);
    }

    @RPCPacket(RLMBIP)
    public static void resetLivingMotionModifierByItemPacket(RPCSender sender, UUID playerUUID) {

        //does what the name implies, testing pending
        MinecraftServer server = Objects.requireNonNull(sender.asPlayer()).getServer();
        ServerPlayer serverPlayer = null;

        if (server != null) {
            serverPlayer = server.getPlayerList().getPlayer(playerUUID);
        }

        ServerPlayerPatch serverPlayerPatch = EpicFightCapabilities.getServerPlayerPatch(serverPlayer);

        if (serverPlayerPatch != null) {
            serverPlayerPatch.modifyLivingMotionByCurrentItem(false);
        }


    }



    @RPCPacket(playCamAnim)
    public static void setPlayCamAnim(ResourceLocation id, boolean Loop, boolean LockMouse, boolean useWorldSpace, Vector3f origin){
        PacketDelegations.startCamAnimOnClient(id, Loop, LockMouse, useWorldSpace, new Vec3(origin));
    }

    @RPCPacket(destroyLocalFX)
    public static void DestroyLocalVFX(boolean forceDeath, String fxLocation, int id){
        PacketDelegations.destroyFX(forceDeath, fxLocation, id);
    }

    // SERVER BOUND --
    @RPCPacket(handleKunaiTp)
    public static void HandleKunaiTP(RPCSender entity){
        ServerSidePacketDelegations.handleKunaiTeleport(entity);
    }

    @RPCPacket(sendBypassedChatMessage)
    public static void HandleBypassingChatmessage(RPCSender sender, String words){
        ServerSidePacketDelegations.handleBypassingChatMessageFromLocalPlayer(sender, words);
    }

    @RPCPacket(handleQuickTime)
    public static void HandleQuickTime(RPCSender sender, boolean isQteSuccess, String QuickTimeContext){
        ServerSidePacketDelegations.handleQuickTime(sender, new QuickTimeEventHandle.QuickTimeResult(isQteSuccess,QuickTimeContext));
    }


}
