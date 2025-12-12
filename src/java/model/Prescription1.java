/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Lenovo
 */
import java.io.Serializable;

public class Prescription1 implements Serializable {
    private static final long serialVersionUID = 1L;

    private String noPres;
    private String noConsultation;
    private String[] medicaments; // chaque élément peut être "Nom:Fréquence"
    private String dateActuelle;
    private String dateRendezVous;
    private String idMedecin;

    public Prescription1() {
      
    }

    public Prescription1(  String noPres, String noConsultation, String[] medicaments,   String dateActuelle, String dateRendezVous, String idMedecin) {
       
        this.noPres = noPres;
        this.noConsultation = noConsultation;
        this.medicaments = medicaments;
        this.dateActuelle = dateActuelle;
        this.dateRendezVous = dateRendezVous;
        this.idMedecin = idMedecin;
    }

    public String getNoPres() {
        return noPres;
    }

    public String getNoConsultation() {
        return noConsultation;
    }

    public String[] getMedicaments() {
        return medicaments;
    }

    public String getDateActuelle() {
        return dateActuelle;
    }

    public String getDateRendezVous() {
        return dateRendezVous;
    }

    public String getIdMedecin() {
        return idMedecin;
    }


}
