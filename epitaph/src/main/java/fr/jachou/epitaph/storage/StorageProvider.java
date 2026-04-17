package fr.jachou.epitaph.storage;

import fr.jachou.epitaph.api.models.Grave;

import java.util.Collection;
import java.util.List;

public interface StorageProvider {
    List<Grave> loadGraves();

    void saveGraves(Collection<Grave> graves);
}
