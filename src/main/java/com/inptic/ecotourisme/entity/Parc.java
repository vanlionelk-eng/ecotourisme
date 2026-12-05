package com.inptic.ecotourisme.entity;

import org.springframework.core.io.ClassPathResource;

import java.nio.file.Files;
import java.nio.file.Path;

public enum Parc {
    LOANGO("Parc national de Loango"),
    LOPE("Parc national de la Lopé"),
    IVINDO("Parc national d'Ivindo");

    /** Dossier des images, lu directement sur le disque (relatif à la racine du projet). */
    public static final String DOSSIER_IMAGES = "src/main/resources/static/images/parcs";

    private static final String[] EXTENSIONS = {"jpg", "jpeg", "png", "webp", "JPG", "JPEG", "PNG", "WEBP"};

    private final String libelle;

    Parc(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    /**
     * Chemin web de l'image du parc : une photo loango.jpg / lope.jpg / ivindo.jpg (ou .jpeg, .png, .webp)
     * placée dans le dossier des images est utilisée en priorité ; sinon l'illustration .svg par défaut.
     */
    public String getImage() {
        String nom = name().toLowerCase();
        for (String ext : EXTENSIONS) {
            String fichier = nom + "." + ext;
            if (Files.exists(Path.of(DOSSIER_IMAGES, fichier))
                    || new ClassPathResource("static/images/parcs/" + fichier).exists()) {
                return "/images/parcs/" + fichier;
            }
        }
        return "/images/parcs/" + nom + ".svg";
    }
}
