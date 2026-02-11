package api.lalo.mava.file.hash;

import api.lalo.mava.PojaGenerated;

@PojaGenerated
public record FileHash(FileHashAlgorithm algorithm, String value) {}
