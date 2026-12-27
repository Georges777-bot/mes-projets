#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Démineur en Python avec Tkinter
Clic gauche : creuser | Clic droit : drapeau 🚩
"""

import tkinter as tk
from random import sample

# ==================== VARIABLES GLOBALES ====================

LIGNES = 10
COLONNES = 10
NB_BOMBES = 15

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_CASE = "#333333"
COULEUR_CASE_OUVERTE = "#222222"
COULEUR_INSTRUCTIONS = "gray"

# Couleur de chaque chiffre
COULEURS_CHIFFRES = {
    1: "#40e0d0", 2: "#2ed573", 3: "#ff4757", 4: "#5352ed",
    5: "#ffa502", 6: "#eccc68", 7: "white", 8: "gray"
}

bombes = set()       # positions (ligne, colonne) des bombes
ouvertes = set()     # cases déjà creusées
drapeaux = set()     # cases avec un drapeau
boutons = {}         # (ligne, colonne) -> bouton
premier_clic = True
jeu_termine = False
temps = 0
timer_id = None

fenetre = None
label_score = None
label_message = None

# ==================== LOGIQUE ====================

def voisins(ligne, colonne):
    resultat = []
    for dl in (-1, 0, 1):
        for dc in (-1, 0, 1):
            if dl == 0 and dc == 0:
                continue
            l, c = ligne + dl, colonne + dc
            if 0 <= l < LIGNES and 0 <= c < COLONNES:
                resultat.append((l, c))
    return resultat

def nombre_bombes_autour(ligne, colonne):
    return sum(1 for v in voisins(ligne, colonne) if v in bombes)

def placer_bombes(ligne_interdite, colonne_interdite):
    global bombes
    # Le premier clic et ses voisins sont toujours sûrs
    interdites = {(ligne_interdite, colonne_interdite)} | set(voisins(ligne_interdite, colonne_interdite))
    toutes = [(l, c) for l in range(LIGNES) for c in range(COLONNES) if (l, c) not in interdites]
    bombes = set(sample(toutes, NB_BOMBES))

def afficher_score():
    if label_score:
        restantes = NB_BOMBES - len(drapeaux)
        label_score.config(text=f"💣 Bombes restantes : {restantes} | ⏱️ {temps}s")

def demarrer_timer():
    global temps, timer_id
    if jeu_termine:
        return
    temps += 1
    afficher_score()
    timer_id = fenetre.after(1000, demarrer_timer)

def reveler(ligne, colonne):
    """Ouvre une case, et toutes les cases vides autour si c'est un 0."""
    if (ligne, colonne) in ouvertes or (ligne, colonne) in drapeaux:
        return
    ouvertes.add((ligne, colonne))
    bouton = boutons[(ligne, colonne)]
    nombre = nombre_bombes_autour(ligne, colonne)

    if nombre == 0:
        bouton.config(text="", bg=COULEUR_CASE_OUVERTE, relief="sunken")
        for l, c in voisins(ligne, colonne):
            reveler(l, c)
    else:
        bouton.config(text=str(nombre), fg=COULEURS_CHIFFRES[nombre],
                      bg=COULEUR_CASE_OUVERTE, relief="sunken",
                      font=("Arial", 14, "bold"))

def verifier_victoire():
    global jeu_termine
    if len(ouvertes) == LIGNES * COLONNES - NB_BOMBES:
        jeu_termine = True
        label_message.config(text=f"🏆 Gagné en {temps} secondes !", fg=COULEUR_SCORE)
        for pos in bombes:
            boutons[pos].config(text="🚩", bg=COULEUR_CASE)

def clic_gauche(ligne, colonne):
    global premier_clic, jeu_termine
    if jeu_termine or (ligne, colonne) in drapeaux or (ligne, colonne) in ouvertes:
        return

    if premier_clic:
        premier_clic = False
        placer_bombes(ligne, colonne)
        demarrer_timer()

    if (ligne, colonne) in bombes:
        jeu_termine = True
        for l, c in bombes:
            boutons[(l, c)].config(text="💣", bg="#ff4757")
        boutons[(ligne, colonne)].config(bg="red")
        label_message.config(text="💀 Boom ! Tu as marché sur une bombe", fg="#ff4757")
        return

    reveler(ligne, colonne)
    verifier_victoire()

def clic_droit(event, ligne, colonne):
    if jeu_termine or (ligne, colonne) in ouvertes:
        return
    bouton = boutons[(ligne, colonne)]
    if (ligne, colonne) in drapeaux:
        drapeaux.remove((ligne, colonne))
        bouton.config(text="")
    else:
        drapeaux.add((ligne, colonne))
        bouton.config(text="🚩")
    afficher_score()

def initialiser_jeu():
    global bombes, ouvertes, drapeaux, premier_clic, jeu_termine, temps, timer_id
    bombes, ouvertes, drapeaux = set(), set(), set()
    premier_clic = True
    jeu_termine = False
    temps = 0
    if timer_id:
        fenetre.after_cancel(timer_id)
        timer_id = None
    for bouton in boutons.values():
        bouton.config(text="", bg=COULEUR_CASE, fg="white", relief="raised")
    label_message.config(text="")
    afficher_score()

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, label_score, label_message

    fenetre = tk.Tk()
    fenetre.title("Démineur 💣")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Démineur 💣", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    label_score = tk.Label(fenetre, text="", font=("Arial", 14),
                           bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_score.pack(pady=5)

    label_message = tk.Label(fenetre, text="", font=("Arial", 14, "bold"),
                             bg=COULEUR_FOND, fg=COULEUR_TITRE)
    label_message.pack()

    grille = tk.Frame(fenetre, bg=COULEUR_FOND)
    grille.pack(padx=10, pady=5)

    for ligne in range(LIGNES):
        for colonne in range(COLONNES):
            bouton = tk.Button(
                grille, text="", width=3, height=1,
                font=("Arial", 14, "bold"),
                bg=COULEUR_CASE, fg="white",
                activebackground="#444444",
                command=lambda l=ligne, c=colonne: clic_gauche(l, c)
            )
            bouton.grid(row=ligne, column=colonne, padx=1, pady=1)
            bouton.bind("<Button-3>", lambda e, l=ligne, c=colonne: clic_droit(e, l, c))
            boutons[(ligne, colonne)] = bouton

    tk.Button(fenetre, text="🔄 Recommencer", font=("Arial", 12, "bold"),
              bg=COULEUR_SCORE, fg="black", activebackground=COULEUR_SCORE,
              command=initialiser_jeu).pack(pady=5)

    tk.Label(fenetre, text="Clic gauche pour creuser | Clic droit pour un drapeau 🚩",
             font=("Arial", 10), bg=COULEUR_FOND, fg=COULEUR_INSTRUCTIONS).pack(pady=(0, 10))

    afficher_score()
    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()