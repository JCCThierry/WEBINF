/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Lenovo
 */
import java.io.*;

public class Consultation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String noConsultation;
    private double fraisConsultation;
    private String typePathologiePat;
    private String idPat;

    public Consultation() {}

    public Consultation(String noConsultation, String typePathologiePat, double fraisConsultation, String idPat) {
        this.noConsultation = noConsultation;
        this.fraisConsultation = fraisConsultation;
        this.typePathologiePat = typePathologiePat;
        this.idPat = idPat;
    }

    public void afficher() {
        System.out.println("Numéro consultation : " + noConsultation);
        System.out.println("Frais consultation : " + fraisConsultation);
        System.out.println("Type pathologie    : " + typePathologiePat);
        System.out.println("ID patient         : " + idPat);
        System.out.println("----------------------------------");
    }

    // Getters et Setters
    public String getNoConsultation() { return noConsultation; }
    public void setNoConsultation(String noConsultation) { this.noConsultation = noConsultation; }

    public double getFraisConsultation() { return fraisConsultation; }
    public void setFraisConsultation(double fraisConsultation) { this.fraisConsultation = fraisConsultation; }

    public String getTypePathologiePat() { return typePathologiePat; }
    public void setTypePathologiePat(String typePathologiePat) { this.typePathologiePat = typePathologiePat; }

    public String getIdPat() { return idPat; }
    public void setIdPat(String idPat) { this.idPat = idPat; }
}

