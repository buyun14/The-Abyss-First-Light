package net.yezon.theabyss.fabric.mixin.event.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.yezon.theabyss.fabric.event.FabricBlockCaptureState;
import net.yezon.theabyss.fabric.event.FabricBlockSnapshot;
import net.yezon.theabyss.fabric.event.LevelFabricEvents;
import net.yezon.theabyss.util.CaptureStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Level.class)
public abstract class LevelBlockCaptureMixin implements FabricBlockCaptureState {
    @Unique
    private static final Object THEABYSS_NO_SNAPSHOT = new Object();

    @Unique
    private int theabyss$restoreDepth;

    @Unique
    private int theabyss$skipNotifyDepth;

    @Unique
    private final CaptureStack<FabricBlockSnapshot> theabyss$captureStack = new CaptureStack<>();

    @Unique
    private final ArrayDeque<Object> theabyss$pending = new ArrayDeque<>();

    @Override
    public boolean theabyss$capturing() {
        return this.theabyss$captureStack.isCapturing();
    }

    @Override
    public List<FabricBlockSnapshot> theabyss$beginCapture() {
        return this.theabyss$captureStack.begin();
    }

    @Override
    public List<FabricBlockSnapshot> theabyss$endCapture(List<FabricBlockSnapshot> scope) {
        return this.theabyss$captureStack.end(scope);
    }

    @Override
    public boolean theabyss$addSnapshot(FabricBlockSnapshot snapshot) {
        return this.theabyss$captureStack.add(snapshot);
    }

    @Override
    public void theabyss$removeSnapshot(FabricBlockSnapshot snapshot) {
        this.theabyss$captureStack.remove(snapshot);
    }

    @Override
    public boolean theabyss$restoring() {
        return this.theabyss$restoreDepth > 0;
    }

    @Override
    public void theabyss$beginRestoring() {
        this.theabyss$restoreDepth++;
    }

    @Override
    public void theabyss$endRestoring() {
        this.theabyss$restoreDepth = Math.max(0, this.theabyss$restoreDepth - 1);
    }

    @ModifyArg(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/chunk/LevelChunk;setBlockState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Lnet/minecraft/world/level/block/state/BlockState;"),
        index = 0)
    private BlockPos theabyss$snapshotBlock(BlockPos pos, @Local(argsOnly = true, ordinal = 0) int flags) {
        if (this.theabyss$capturing()) {
            FabricBlockSnapshot snapshot = LevelFabricEvents.snapshotBeforeSet((Level)(Object)this, pos, flags);
            this.theabyss$pending.push(snapshot != null ? snapshot : THEABYSS_NO_SNAPSHOT);
        }
        return pos;
    }

    @ModifyExpressionValue(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/chunk/LevelChunk;setBlockState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Lnet/minecraft/world/level/block/state/BlockState;"))
    private @Nullable BlockState theabyss$capturedBlock(@Nullable BlockState old) {
        if (!this.theabyss$capturing() || this.theabyss$pending.isEmpty()) {
            return old;
        }
        if (this.theabyss$pending.pop() instanceof FabricBlockSnapshot snapshot) {
            if (old == null) {
                LevelFabricEvents.dropSnapshot((Level)(Object)this, snapshot);
            } else {
                this.theabyss$skipNotifyDepth++;
            }
        }
        return old;
    }

    @ModifyExpressionValue(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 0))
    private @Nullable BlockState theabyss$skipCapturedNotify(BlockState current) {
        if (this.theabyss$skipNotifyDepth > 0) {
            this.theabyss$skipNotifyDepth--;
            return null;
        }
        return current;
    }
}
