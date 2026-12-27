#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Pendu en Python avec Tkinter
Clique sur les lettres pour deviner le mot secret
"""

import tkinter as tk
from random import choice

# ==================== VARIABLES GLOBALES ====================

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_BOUTON = "#333333"
COULEUR_BONNE = "#2ed573"
COULEUR_MAUVAISE = "#ff4757"
COULEUR_INSTRUCTIONS = "gray"
COULEUR_POTENCE = "#8b5a2b"
COULEUR_BONHOMME = "white"

# [mot, indice]
MOTS = [
    ["PYTHON", "Le meilleurs langage"],
    ["SERPENT", "l'animal preférés des femmes"],
    ["TETRIS", "le jeu du maçon"],
    ["ORDINATEUR", "mailleurs invention de l'homme"],
    ["FOOTBALL", "Le meilleurs sport"],
    ["YAOUNDE", "La capitale"],
    ["DOUALA", "La capitale économique"],
    ["BANANE", "BANANA"],
    ["ELEPHANT", "Le plus gros animal terrestre"],
    ["GUITARE", "Instrument à 6 cordes"],
    ["MONTAGNE", "Le mont Cameroun en est une"],
    ["CHOCOLAT", "On en fait avec du cacao"],
    ["AVION", "Il vole dans le ciel"],
    ["BIBLIOTHEQUE", "Plein de livres"],
    ["CROCODILE", "l'animal de Niska"],
    ["ARCENCIEL", "les woubis"],
    ["PIRATE", "One piece"],
    ["DRAGON", "Ball Z"],
    ["UNIVERS", "TROU NOIR"],
    ["AMITIE", "MON SANG"],
]

MAX_ERREURS = 7

mot_secret = ""
indice = ""
lettres_trouvees = set()
lettres_essayees = set()
erreurs = 0
victoires = 0
defaites = 0
jeu_termine = False

fenetre = None
canvas_principal = None
label_score = None
label_mot = None
label_indice = None
label_message = None
boutons_lettres = {}

# ==================== LOGIQUE ====================

def afficher_score():
    label_score.config(
        text=f"✅ Victoires : {victoires} | ❌ Défaites : {defaites} | "
             f"Erreurs : {erreurs}/{MAX_ERREURS}"
    )

def afficher_mot():
    texte = " ".join(
        lettre if lettre in lettres_trouvees else "_"
        for lettre in mot_secret
    )
    label_mot.config(text=texte)

def dessiner_pendu():
    canvas_principal.delete("all")
    # Potence, toujours dessinée
    canvas_principal.create_line(40, 230, 160, 230, fill=COULEUR_POTENCE, width=6)   # sol
    canvas_principal.create_line(70, 230, 70, 30, fill=COULEUR_POTENCE, width=6)     # poteau
    canvas_principal.create_line(70, 30, 170, 30, fill=COULEUR_POTENCE, width=6)     # poutre
    canvas_principal.create_line(170, 30, 170, 60, fill=COULEUR_POTENCE, width=3)    # corde

    # Le bonhomme, un morceau par erreur
    if erreurs >= 1:  # tête
        canvas_principal.create_oval(145, 60, 195, 110, outline=COULEUR_BONHOMME, width=3)
    if erreurs >= 2:  # corps
        canvas_principal.create_line(170, 110, 170, 170, fill=COULEUR_BONHOMME, width=3)
    if erreurs >= 3:  # bras gauche
        canvas_principal.create_line(170, 125, 140, 150, fill=COULEUR_BONHOMME, width=3)
    if erreurs >= 4:  # bras droit
        canvas_principal.create_line(170, 125, 200, 150, fill=COULEUR_BONHOMME, width=3)
    if erreurs >= 5:  # jambe gauche
        canvas_principal.create_line(170, 170, 145, 205, fill=COULEUR_BONHOMME, width=3)
    if erreurs >= 6:  # jambe droite
        canvas_principal.create_line(170, 170, 195, 205, fill=COULEUR_BONHOMME, width=3)
    if erreurs >= 7:  # yeux en croix
        for x in (158, 178):
            canvas_principal.create_line(x, 78, x + 8, 86, fill=COULEUR_MAUVAISE, width=2)
            canvas_principal.create_line(x + 8, 78, x, 86, fill=COULEUR_MAUVAISE, width=2)

def nouvelle_partie():
    global mot_secret, indice, lettres_trouvees, lettres_essayees, erreurs, jeu_termine
    mot_secret, indice = choice(MOTS)
    lettres_trouvees = set()
    lettres_essayees = set()
    erreurs = 0
    jeu_termine = False
    label_indice.config(text=f"💡 Indice : {indice}")
    label_message.config(text="")
    for bouton in boutons_lettres.values():
        bouton.config(bg=COULEUR_BOUTON, fg="white", state="normal")
    afficher_score()
    afficher_mot()
    dessiner_pendu()

def essayer_lettre(lettre):
    global erreurs, victoires, defaites, jeu_termine
    if jeu_termine or lettre in lettres_essayees:
        return
    lettres_essayees.add(lettre)
    bouton = boutons_lettres[lettre]

    if lettre in mot_secret:
        lettres_trouvees.add(lettre)
        bouton.config(bg=COULEUR_BONNE, fg="black", state="disabled")
        label_message.config(text=f"✅ Oui, il y a un {lettre} !", fg=COULEUR_BONNE)
    else:
        erreurs += 1
        bouton.config(bg=COULEUR_MAUVAISE, fg="white", state="disabled")
        label_message.config(text=f"❌ Non, pas de {lettre}...", fg=COULEUR_MAUVAISE)

    afficher_mot()
    dessiner_pendu()
    afficher_score()

    # Victoire ?
    if all(lettre in lettres_trouvees for lettre in mot_secret):
        jeu_termine = True
        victoires += 1
        label_message.config(text=f"🏆 Gagné ! Le mot était {mot_secret}", fg=COULEUR_SCORE)
        afficher_score()
    # Défaite ?
    elif erreurs >= MAX_ERREURS:
        jeu_termine = True
        defaites += 1
        label_mot.config(text=" ".join(mot_secret))
        label_message.config(text=f"💀 Pendu ! Le mot était {mot_secret}", fg=COULEUR_MAUVAISE)
        afficher_score()

def traiter_clavier(event):
    lettre = event.keysym.upper()
    if len(lettre) == 1 and "A" <= lettre <= "Z":
        essayer_lettre(lettre)

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, canvas_principal, label_score, label_mot, label_indice, label_message

    fenetre = tk.Tk()
    fenetre.title("Pendu 🪢")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Pendu 🪢", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    label_score = tk.Label(fenetre, text="", font=("Arial", 12),
                           bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_score.pack(pady=5)

    canvas_principal = tk.Canvas(fenetre, width=260, height=250,
                                 bg=COULEUR_FOND, highlightthickness=0)
    canvas_principal.pack()

    label_mot = tk.Label(fenetre, text="", font=("Arial", 28, "bold"),
                         bg=COULEUR_FOND, fg=COULEUR_TITRE)
    label_mot.pack(pady=5)

    label_indice = tk.Label(fenetre, text="", font=("Arial", 12),
                            bg=COULEUR_FOND, fg=COULEUR_INSTRUCTIONS)
    label_indice.pack()

    label_message = tk.Label(fenetre, text="", font=("Arial", 13, "bold"),
                             bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_message.pack(pady=5)

    # Clavier de lettres, 2 lignes
    for ligne_lettres in ["ABCDEFGHIJKLM", "NOPQRSTUVWXYZ"]:
        cadre = tk.Frame(fenetre, bg=COULEUR_FOND)
        cadre.pack(pady=2)
        for lettre in ligne_lettres:
            bouton = tk.Button(
                cadre, text=lettre, font=("Arial", 12, "bold"),
                width=3, pady=4,
                bg=COULEUR_BOUTON, fg="white", activebackground="#444444",
                command=lambda l=lettre: essayer_lettre(l)
            )
            bouton.pack(side="left", padx=2)
            boutons_lettres[lettre] = bouton

    tk.Button(fenetre, text="🔄 Nouveau mot", font=("Arial", 12, "bold"),
              bg=COULEUR_SCORE, fg="black", activebackground="#2bc4b5",
              command=nouvelle_partie).pack(pady=12)

    fenetre.bind("<Key>", traiter_clavier)
    fenetre.focus_set()

    nouvelle_partie()
    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()