package view;

import java.io.PrintWriter;

public class PatientPage {
    public static void render(PrintWriter out) {
        out.println("""
            <%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
            <%@ page import="java.sql.*" %>
            <%
                if (session == null || session.getAttribute("username") == null) {
                    response.sendRedirect("login.jsp");
                    return;
                }
                String username = (String) session.getAttribute("username");
                String nomComplet = (String) session.getAttribute("nomComplet");
                String adresse = (String) session.getAttribute("adresse");
                String tel = (String) session.getAttribute("tel");
            %>
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Interface Patient</title>
                <style>
                    body { font-family: Arial; background: #f5f5f5; margin:0; padding:0;}
                    header { background: #2d89ef; color:white; padding:15px; text-align:center; font-size:22px;}
                    nav { display:flex; justify-content: space-between; align-items:center; padding:10px 20px; background-color:#1b5fbd;}
                    nav button { background:#ff4b4b; color:white; border:none; padding:10px 20px; font-size:15px; border-radius:6px; cursor:pointer; transition:0.3s;}
                    nav button:hover { background:#d32f2f; }
                    .container { margin:20px auto; padding:20px; background:white; border-radius:10px; box-shadow:0 0 10px #ccc; text-align:center; max-width:1000px;}
                    .btn { display:inline-block; margin:10px; padding:12px 25px; background:#2d89ef; color:white; text-decoration:none; border-radius:8px; font-size:16px; transition:0.3s; cursor:pointer;}
                    .btn:hover { background:#1b5fbd; transform:scale(1.05); box-shadow:0 6px 12px rgba(0,0,0,0.1); }
                    table { width:90%; margin:20px auto; border-collapse:collapse; }
                    table, th, td { border:1px solid #ccc; padding:10px; text-align:left; }
                    th { background:#2d89ef; color:white; }
                    tr:hover { background-color:#e6f0ff; cursor:pointer; transform:scale(1.02); box-shadow:0 0 12px rgba(0,0,0,0.3);}
                    #searchInput { margin-bottom:10px; padding:8px; width:50%; font-size:16px; }
                </style>
            </head>
            <body>
            <header>
                👤 Bienvenue <%= nomComplet != null ? nomComplet : username %>
            </header>

            <nav>
                <div>
                    <button id="voirMedecins" class="btn">👨‍⚕️ Voir Médecins</button>
                    <button id="infosPatient" class="btn">📝 Infos Personnels</button>
                    <button class="btn">🌐 Rendez-vous 💖</button>
                    <button class="btn">➕ Prendre Rendez-vous 💖</button>
                </div>
                <button onclick="if(confirm('Voulez-vous vraiment vous déconnecter ?')) window.location.href='index.html';">Déconnexion</button>
            </nav>

            <div class="container">
                <div id="dynamicContent"></div>

                <!-- Formulaire de rendez-vous -->
                <div id="rendezVousFormContainer" style="display:none; margin-top:20px;">
                    <h3>Prendre un rendez-vous 💖</h3>
                    <form id="rendezVousForm" style="text-align:left; max-width:500px; margin:auto;">
                        <label for="specialite">Spécialité :</label><br>
                        <select id="specialiteForm" name="specialite" required style="width:100%; padding:8px; margin-bottom:10px;">
                            <option value="">-- Choisir une spécialité --</option>
                        </select><br>

                        <label for="medecin">Médecin :</label><br>
                        <select id="medecin" name="NomCompletMedecin" required style="width:100%; padding:8px; margin-bottom:10px;">
                            <option value="">-- Choisir un médecin --</option>
                        </select><br>

                        <label for="dateRdv">Date :</label><br>
                        <input type="date" id="dateRdv" name="dateRendezvous" required style="width:100%; padding:8px; margin-bottom:10px;"><br>
   
                        <label for="patient">Nom du patient :</label><br>
                        <input type="text" id="patient" name="NomCompletPatient" value="<%= nomComplet != null ? nomComplet : username %>" readonly style="width:100%; padding:8px; margin-bottom:10px;"><br>

                        <button type="submit" class="btn">Prendre rendez-vous</button>
                    </form>
                    <p id="rendezVousMsg" style="text-align:center; margin-top:10px;"></p>
                </div>

                <!-- Tableau Médecins -->
                <div id="medecinsTableContainer" style="display:none;">
                    <input type="text" id="searchInput" placeholder="Rechercher un médecin..." onkeyup="filterTable()" style="margin-bottom:10px; padding:8px; width:50%; font-size:16px;">
                    <table id="medecinsTable">
                        <tr>
                            <th>ID</th>
                            <th>NomComplet</th>
                            <th>Spécialité</th>
                            <th>Adresse</th>
                            <th>Statut</th>
                            <th>Téléphone</th>
                        </tr>
                    </table>
                </div>
                    
                                <!-- Tableau des rendez-vous -->
<div id="rendezVousTableContainer" style="display:none; margin-top:20px;">
    <h3>Mes Rendez-vous 💖</h3>
    <table id="rendezVousTable" style="width:90%; margin:auto; border-collapse:collapse;">
        <tr>
            <th>ID</th>
            <th>Médecin</th>
            <th>Date du rendez-vous</th>
            <th>Date d'enregistrement</th>
        </tr>
    </table>
</div>

            </div>

            <script>
                const btnMed = document.getElementById('voirMedecins');
                const btnInfos = document.getElementById('infosPatient');
                const btnPrendreRdv = document.querySelectorAll('.btn')[3];
                const dynamicContent = document.getElementById('dynamicContent');
                const medContainer = document.getElementById('medecinsTableContainer');
                const table = document.getElementById('medecinsTable');
                const rdvContainer = document.getElementById('rendezVousFormContainer');
                const rdvForm = document.getElementById('rendezVousForm');
                const rdvMsg = document.getElementById('rendezVousMsg');
                const medInput = document.getElementById('medecin');
                const specSelect = document.getElementById('specialiteForm');

                // Charger les spécialités
                window.addEventListener('DOMContentLoaded', async () => {
                    try {
                        const res = await fetch('<%= request.getContextPath() %>/SpecialiteAPI');
                        const data = await res.json();
                        data.forEach(spec => {
                            const opt = document.createElement('option');
                            opt.value = spec;
                            opt.textContent = spec;
                            specSelect.appendChild(opt);
                        });
                    } catch(e) {
                        console.error('Erreur chargement spécialités', e);
                        specSelect.innerHTML = '<option disabled>Erreur chargement spécialités</option>';
                    }
                });

                // Mettre à jour les médecins selon la spécialité choisie
                specSelect.addEventListener('change', async () => {
                    const spec = specSelect.value;
                    medInput.innerHTML = '<option value="">-- Choisir un médecin --</option>';
                    if(spec) {
                        try {
                            const res = await fetch('<%= request.getContextPath() %>/MedecinAPI');
                            const data = await res.json();
                            data.filter(m => m.Specialite === spec).forEach(m => {
                                const opt = document.createElement('option');
                                opt.value = m.NomComplet;
                                opt.textContent = m.NomComplet;
                                medInput.appendChild(opt);
                            });
                        } catch(e) {
                            console.error('Erreur chargement médecins', e);
                            medInput.innerHTML = '<option disabled>Erreur chargement médecins</option>';
                        }
                    }
                });

                // Afficher la liste des médecins
                btnMed.onclick = async () => {
                    hideAllSections();
                    rdvContainer.style.display = 'none';
                    dynamicContent.innerHTML = '';
                    medContainer.style.display = 'block';
                    table.innerHTML = '<tr><th>ID</th><th>NomComplet</th><th>Spécialité</th><th>Adresse</th><th>Statut</th><th>Téléphone</th></tr>';
                    try {
                        const res = await fetch('<%= request.getContextPath() %>/MedecinAPI');
                        const data = await res.json();
                        data.forEach(m => {
                            let row = table.insertRow();
                            row.insertCell(0).textContent = m.idMed;
                            row.insertCell(1).textContent = m.NomComplet;
                            row.insertCell(2).textContent = m.Specialite;
                            row.insertCell(3).textContent = m.Adresse;
                            row.insertCell(4).textContent = m.Statut;
                            row.insertCell(5).textContent = m.tel;

                            row.onclick = () => {
                                medInput.value = m.NomComplet;
                                medContainer.style.display = 'none';
                                rdvContainer.style.display = 'block';
                                dynamicContent.innerHTML = '';
                                rdvMsg.textContent = '';
                            };
                        });
                    } catch(e) {
                        console.error(e);
                        dynamicContent.innerHTML = '<p style="color:red;">Erreur lors du chargement des médecins.</p>';
                    }
                };

                // Infos patient
                btnInfos.onclick = () => {
                hideAllSections();
                    medContainer.style.display = 'none';
                    rdvContainer.style.display = 'none';
                    dynamicContent.innerHTML = `
                        <table style="width:50%; margin:20px auto; border-collapse:collapse; border:1px solid #ccc;">
                            <tr><th style="background:#2d89ef; color:white;">Nom Complet</th><td><%= nomComplet != null ? nomComplet : username %></td></tr>
                            <tr><th style="background:#2d89ef; color:white;">Téléphone</th><td><%= tel != null ? tel : "Non renseigné" %></td></tr>
                            <tr><th style="background:#2d89ef; color:white;">Adresse</th><td><%= adresse != null ? adresse : "Non renseigné" %></td></tr>
                            <tr><th style="background:#2d89ef; color:white;">Username</th><td><%= username %></td></tr>
                        </table>
                    `;
                };

                // Afficher le formulaire
                btnPrendreRdv.onclick = () => {
                    hideAllSections();
                    medContainer.style.display = 'none';
                    dynamicContent.innerHTML = '';
                    rdvContainer.style.display = 'block';
                    rdvMsg.textContent = '';
                };

                // Filtre de recherche
                function filterTable() {
                    let input = document.getElementById('searchInput').value.toLowerCase();
                    for (let i=1; i<table.rows.length; i++) {
                        let row = table.rows[i];
                        let name = row.cells[1].textContent.toLowerCase();
                        let spec = row.cells[2].textContent.toLowerCase();
                        row.style.display = (name.includes(input) || spec.includes(input)) ? "" : "none";
                    }
                }
      
                // Envoi formulaire rendez-vous
     rdvForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const formData = new FormData(rdvForm);
    const data = new URLSearchParams(formData);

    try {
        const res = await fetch('<%= request.getContextPath() %>/RendezVousAPI', {
            method: 'POST',
            body: data
        });
        const result = await res.json();

        if (result.status === "success") {
            rdvMsg.style.color = 'green';
            rdvMsg.textContent = result.message + " ✅";
            rdvForm.reset();

            // Remettre le nom du patient auto
            document.getElementById("patient").value = "<%= nomComplet != null ? nomComplet : username %>";
        } else {
            rdvMsg.style.color = 'red';
            rdvMsg.textContent = 'Erreur : ' + (result.message || 'Impossible de prendre le rendez-vous');
        }
    } catch (err) {
        rdvMsg.style.color = 'red';
        rdvMsg.textContent = 'Erreur réseau : ' + err.message;
    }
});

/////////////////////
const btnRdv = document.querySelectorAll('.btn')[2]; // Bouton "Rendez-vous 💖"
const rdvTableContainer = document.getElementById('rendezVousTableContainer');
const rdvTable = document.getElementById('rendezVousTable');

// Fonction pour cacher toutes les sections
function hideAllSections() {
    medContainer.style.display = 'none';       // cache tableau médecins
    rdvContainer.style.display = 'none';       // cache formulaire rendez-vous
    rdvTableContainer.style.display = 'none';  // cache tableau rendez-vous
    dynamicContent.innerHTML = '';             // vide contenu infos patient
}

btnRdv.onclick = async () => {
    // On commence par tout masquer
   
    hideAllSections();

    // Puis on affiche uniquement la section rendez-vous
    rdvTableContainer.style.display = 'block';

    // Réinitialiser le tableau avant de le remplir
    rdvTable.innerHTML = `
        <tr>
            <th>ID</th>
            <th>Médecin</th>
            <th>Date du rendez-vous</th>
            <th>Date d'enregistrement</th>
        </tr>
    `;

    try {
        const res = await fetch('<%= request.getContextPath() %>/RendezVousPatientAPI');
        const data = await res.json();

        if (data.status === "error") {
            rdvTable.innerHTML += `<tr><td colspan="4" style="color:red; text-align:center;">${data.message}</td></tr>`;
            return;
        }

        data.forEach(r => {
            let row = rdvTable.insertRow();
            row.insertCell(0).textContent = r.idRendezvous;
            row.insertCell(1).textContent = r.NomCompletMedecin;
            row.insertCell(2).textContent = r.dateRendezvous;
            row.insertCell(3).textContent = r.dateActuelle;
        });
    } catch(e) {
        rdvTable.innerHTML += `<tr><td colspan="4" style="color:red; text-align:center;">Erreur lors du chargement</td></tr>`;
        console.error(e);
    }
};

            </script>
            </body>
            </html>
        """);
    }
}
