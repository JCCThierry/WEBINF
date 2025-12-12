<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*" %>

<%
    // Vérifier session (utiliser l'objet session implicite)
    if (session == null || session.getAttribute("username") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String username = (String) session.getAttribute("username");
    String nom = (String) session.getAttribute("nom");
    String prenom = (String) session.getAttribute("prenom");

    String action = request.getParameter("action");
    String nomComplet = (String) session.getAttribute("nomComplet");
%>

<%
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    if (session == null || session.getAttribute("username") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>


<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Interface Médecin</title>
    <style>
        body { font-family: Arial; background: #f5f5f5; margin:0; padding:0;}
        header { background: #2d89ef; color:white; padding:15px; text-align:center; font-size:22px;}
        .container { margin:20px; padding:20px; background:white; border-radius:10px; box-shadow:0 0 10px #ccc;}
        .btn { display:inline-block; margin:10px; padding:12px 25px; background:#2d89ef; color:white; text-decoration:none; border-radius:8px; font-size:16px; transition:0.3s;}
        .btn:hover { background:#1b5fbd; transform: scale(1.08); box-shadow: 0 8px 16px rgba(0,0,0,0.2);}
        table { width:100%; border-collapse:collapse; margin-top:15px;}
        table, th, td { border:1px solid #ccc; padding:10px; text-align:left;}
        th { background:#2d89ef; color:white;}
        tr.selected { background-color: #ffd966; }
        #searchInput, #searchRdv, #searchPres { margin-bottom: 10px; padding:8px; width:50%; font-size:16px; }
        nav {display: flex; justify-content: space-between; align-items: center; padding: 10px 20px; background-color: #1b5fbd;}
        nav h2 {color: white; margin: 0;}
        nav button {background: #ff4b4b; color: white; border: none; padding: 10px 20px; font-size: 15px; border-radius: 6px; cursor: pointer; transition: 0.3s;}
        nav button:hover {background: #d32f2f;}
        #patientsTable tr, #rdvTable tr, #presTable tr { transition: transform 0.2s ease-in-out, background-color 0.2s;}
        #patientsTable tr:hover, #rdvTable tr:hover, #presTable tr:hover { background-color: #e6f0ff; cursor: pointer; transform: scale(1.02); box-shadow: 0 0 12px rgba(0,0,0,0.3);}
    </style>
</head>
<body>

<header>
    <nav>
        <h2>👨‍⚕️ Dr. <%= nomComplet != null ? nomComplet : "" %></h2>
       <button onclick="if(confirm('Voulez-vous vraiment vous déconnecter ?')) {
    window.location.href='Logout';
}">
    🚪 Déconnexion
</button>

    </nav>
</header>

<div class="container">
    <h2>Tableau de Bord Médecin</h2>
    <p>Connecté en tant que : <b><%= username %></b></p>

    <!-- Boutons -->
    <a class="btn" href="pageMedecin.jsp?action=voirPatients">📄 Voir Liste des Patients</a>
    <a class="btn" href="pageMedecin.jsp?action=voirRendezvous">📅 Voir Rendez-vous en ligne</a>
    <a class="btn" href="pageMedecin.jsp?action=voirPrescription">🩺 Rendez-vous pris à l'hôpital</a>

<%
    if ("voirPatients".equals(action)) {
%>
    <h3>Liste des Patients</h3>
    <input type="text" id="searchInput" placeholder="Rechercher un patient..." onkeyup="filterTable()">
    <table id="patientsTable">
        <tr>
            <th>ID</th>
            <th>NomComplet</th>
            <th>Adresse</th>
            <th>Sexe</th>
            <th>Téléphone</th>
        </tr>
    </table>

    <script>
        async function chargerPatients() {
            let response = await fetch("PatientAPI");
            let patients = await response.json();
            let table = document.getElementById("patientsTable");
            patients.forEach(p => {
                let row = table.insertRow();
                row.insertCell(0).textContent = p.idPat;
                row.insertCell(1).textContent = p.NomComplet;
                row.insertCell(2).textContent = p.Adresse;
                row.insertCell(3).textContent = p.Sexe;
                row.insertCell(4).textContent = p.Tel;
            });
        }
        chargerPatients();

        function filterTable() {
            let input = document.getElementById("searchInput").value.toLowerCase();
            let table = document.getElementById("patientsTable");
            for (let i = 1; i < table.rows.length; i++) {
                let idPat = table.rows[i].cells[0].textContent.toLowerCase();
                let nomComplet = table.rows[i].cells[1].textContent.toLowerCase();
                table.rows[i].style.display = (idPat.includes(input) || nomComplet.includes(input)) ? "" : "none";
            }
        }
    </script>

<%
    } else if ("voirRendezvous".equals(action)) {
%>
    <h3>Liste des Rendez-vous</h3>
    <input type="text" id="searchRdv" placeholder="Rechercher un rendez-vous..." onkeyup="filterRdv()">
    <table id="rdvTable">
        <tr>
            <th>ID</th>
            <th>Patient</th>
            <th>Médecin</th>
            <th>Date Rendez-vous</th>
            <th>Date Enregistrement</th>
        </tr>
    </table>

    <script>
        async function chargerRdv() {
            let response = await fetch("RendezVousMedecinAPI");
            let rdvs = await response.json();
            let table = document.getElementById("rdvTable");
            rdvs.forEach(r => {
                let row = table.insertRow();
                row.insertCell(0).textContent = r.idRendezvous;
                row.insertCell(1).textContent = r.NomCompletPatient;
                row.insertCell(2).textContent = r.NomCompletMedecin;
                row.insertCell(3).textContent = r.dateRendezvous;
                row.insertCell(4).textContent = r.dateActuelle;
            });
        }
        chargerRdv();

        function filterRdv() {
            let input = document.getElementById("searchRdv").value.toLowerCase();
            let table = document.getElementById("rdvTable");
            for (let i = 1; i < table.rows.length; i++) {
                let patient = table.rows[i].cells[1].textContent.toLowerCase();
                let medecin = table.rows[i].cells[2].textContent.toLowerCase();
                table.rows[i].style.display = (patient.includes(input) || medecin.includes(input)) ? "" : "none";
            }
        }
    </script>

<% } else if ("voirPrescription".equals(action)) { %>
<h3>Liste des Rendez-vous de Prescription</h3>
<input type="text" id="searchPres" placeholder="Rechercher une prescription..." onkeyup="filterPres()">

<table id="presTable">
    <tr>
        <th>NoPres</th>
        <th>Consultation</th>
        <th>Patient ID</th>
        <th>Médecin ID</th>
        <th>Date Prescription</th>
        <th>Date Rendez-vous</th>
    </tr>
</table>

<script>
async function chargerPres() {
    let response = await fetch("PrescriptionMedecinAPI");
    let pres = await response.json();
    let table = document.getElementById("presTable");

    pres.forEach(p => {
        let row = table.insertRow();
        row.insertCell(0).textContent = p.NoPres;
        row.insertCell(1).textContent = p.noconsultation;
        row.insertCell(2).textContent = p.idPat1;
        row.insertCell(3).textContent = p.idMed1;
        row.insertCell(4).textContent = p.dateActuelle;
        row.insertCell(5).textContent = p.dateRendezVous;
    });
}
chargerPres();

function filterPres() {
    let input = document.getElementById("searchPres").value.toLowerCase();
    let table = document.getElementById("presTable");
    for (let i = 1; i < table.rows.length; i++) {
        let patientId = table.rows[i].cells[2].textContent.toLowerCase();
        let medId = table.rows[i].cells[3].textContent.toLowerCase();
        if (patientId.includes(input) || medId.includes(input)) {
            table.rows[i].style.display = "";
        } else {
            table.rows[i].style.display = "none";
        }
    }
}
</script>
<% } %>


</div>
</body>
</html>
