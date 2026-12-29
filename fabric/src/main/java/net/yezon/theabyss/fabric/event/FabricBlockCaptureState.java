package net.yezon.theabyss.fabric.event;

import java.util.List;

public interface FabricBlockCaptureState {
    boolean theabyss$capturing();

    List<FabricBlockSnapshot> theabyss$beginCapture();

    List<FabricBlockSnapshot> theabyss$endCapture(List<FabricBlockSnapshot> scope);

    boolean theabyss$addSnapshot(FabricBlockSnapshot snapshot);

    void theabyss$removeSnapshot(FabricBlockSnapshot snapshot);

    boolean theabyss$restoring();

    void theabyss$beginRestoring();

    void theabyss$endRestoring();
}
