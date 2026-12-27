#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Flappy Bird en Python avec Tkinter
Contrôles : Espace ou Clic pour voler, R pour recommencer
"""

import tkinter as tk
from random import randint

# ==================== VARIABLES GLOBALES ====================

LARGEUR = 500
HAUTEUR = 600

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_OISEAU = "#eccc68"
COULEUR_TUYAU = "#2ed573"
COULEUR_TUYAU_BORD = "#1e9e57"
COULEUR_INSTRUCTIONS = "gray"
COULEUR_SOL = "#333333"

OISEAU_X = 100
OISEAU_RAYON = 16
GRAVITE = 0.5
SAUT = -9
TUYAU_LARGEUR = 70
TROU = 160          # taille du passage entre les tuyaux
VITESSE = 4

oiseau_y = HAUTEUR // 2
vitesse_y = 0
tuyaux = []         # liste de [x, hauteur_trou, deja_compte]
score = 0
record = 0
jeu_termine = False
commence = False
compteur = 0

fenetre = None
canvas_principal = None
label_score = None

# ==================== INITIALISATION ====================

def initialiser_jeu():
    global oiseau_y, vitesse_y, tuyaux, score, jeu_termine, commence, compteur
    oiseau_y = HAUTEUR // 2
    vitesse_y = 0
    tuyaux = []
    score = 0
    jeu_termine = False
    commence = False
    compteur = 0
    afficher_score()
    dessiner_jeu()

def creer_tuyau():
    # y du centre du trou, pas trop haut ni trop bas
    centre_trou = randint(150, HAUTEUR - 150)
    tuyaux.append([LARGEUR, centre_trou, False])

# ==================== AFFICHAGE ====================

def afficher_score():
    if label_score:
        label_score.config(text=f"Score : {score} | Record : {record}")

def dessiner_jeu():
    if not canvas_principal:
        return
    canvas_principal.delete("all")

    # Tuyaux
    for x, centre, _ in tuyaux:
        haut_trou = centre - TROU // 2
        bas_trou = centre + TROU // 2
        # Tuyau du haut
        canvas_principal.create_rectangle(x, 0, x + TUYAU_LARGEUR, haut_trou,
                                          fill=COULEUR_TUYAU, outline=COULEUR_TUYAU_BORD, width=3)
        # Tuyau du bas
        canvas_principal.create_rectangle(x, bas_trou, x + TUYAU_LARGEUR, HAUTEUR,
                                          fill=COULEUR_TUYAU, outline=COULEUR_TUYAU_BORD, width=3)

    # Sol
    canvas_principal.create_rectangle(0, HAUTEUR - 20, LARGEUR, HAUTEUR,
                                      fill=COULEUR_SOL, outline="")

    # Oiseau : corps jaune + oeil + bec
    canvas_principal.create_oval(
        OISEAU_X - OISEAU_RAYON, oiseau_y - OISEAU_RAYON,
        OISEAU_X + OISEAU_RAYON, oiseau_y + OISEAU_RAYON,
        fill=COULEUR_OISEAU, outline=""
    )
    canvas_principal.create_oval(
        OISEAU_X + 4, oiseau_y - 8, OISEAU_X + 12, oiseau_y,
        fill="white", outline=""
    )
    canvas_principal.create_oval(
        OISEAU_X + 7, oiseau_y - 6, OISEAU_X + 12, oiseau_y - 1,
        fill="black", outline=""
    )
    canvas_principal.create_polygon(
        OISEAU_X + 12, oiseau_y + 2,
        OISEAU_X + 24, oiseau_y + 6,
        OISEAU_X + 12, oiseau_y + 10,
        fill="#ffa502", outline=""
    )

    # Gros score en haut
    canvas_principal.create_text(LARGEUR // 2, 50, text=str(score),
                                 fill=COULEUR_TITRE, font=("Arial", 40, "bold"))

    cx, cy = LARGEUR // 2, HAUTEUR // 2
    if jeu_termine:
        canvas_principal.create_text(cx, cy - 40, text=f"💀 Game Over ! Score : {score}",
                                     fill=COULEUR_TITRE, font=("Arial", 20, "bold"))
        canvas_principal.create_text(cx, cy, text="Espace ou Clic pour rejouer",
                                     fill=COULEUR_INSTRUCTIONS, font=("Arial", 14))
    elif not commence:
        canvas_principal.create_text(cx, cy + 70, text="Espace ou Clic pour voler 🐤",
                                     fill=COULEUR_INSTRUCTIONS, font=("Arial", 16, "bold"))

# ==================== LOGIQUE ====================

def bouger():
    global oiseau_y, vitesse_y, score, record, jeu_termine, compteur

    if jeu_termine or not commence:
        return

    # Gravité
    vitesse_y += GRAVITE
    oiseau_y += vitesse_y

    # Nouveaux tuyaux toutes les 90 images environ
    compteur += 1
    if compteur % 90 == 0:
        creer_tuyau()

    # Tuyaux qui avancent
    for tuyau in tuyaux:
        tuyau[0] -= VITESSE
        # Point quand on dépasse un tuyau
        if not tuyau[2] and tuyau[0] + TUYAU_LARGEUR < OISEAU_X:
            tuyau[2] = True
            score += 1
            if score > record:
                record = score
            afficher_score()

    # Enlever les tuyaux sortis de l'écran
    tuyaux[:] = [t for t in tuyaux if t[0] + TUYAU_LARGEUR > 0]

    # Collision sol / plafond
    if oiseau_y + OISEAU_RAYON >= HAUTEUR - 20 or oiseau_y - OISEAU_RAYON <= 0:
        jeu_termine = True

    # Collision tuyaux
    for x, centre, _ in tuyaux:
        if OISEAU_X + OISEAU_RAYON > x and OISEAU_X - OISEAU_RAYON < x + TUYAU_LARGEUR:
            if oiseau_y - OISEAU_RAYON < centre - TROU // 2 or oiseau_y + OISEAU_RAYON > centre + TROU // 2:
                jeu_termine = True

    dessiner_jeu()

def boucle_jeu():
    bouger()
    fenetre.after(16, boucle_jeu)

# ==================== CONTRÔLES ====================

def voler():
    global vitesse_y, commence
    if jeu_termine:
        initialiser_jeu()
        return
    commence = True
    vitesse_y = SAUT
    dessiner_jeu()

def traiter_clavier(event):
    if event.keysym == "space":
        voler()
    elif event.keysym in ("r", "R"):
        initialiser_jeu()

def bouton_recommencer():
    initialiser_jeu()
    fenetre.focus_set()

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, canvas_principal, label_score

    fenetre = tk.Tk()
    fenetre.title("Flappy Bird 🐤")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Flappy Bird 🐤", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    label_score = tk.Label(fenetre, text="", font=("Arial", 14),
                           bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_score.pack(pady=5)

    canvas_principal = tk.Canvas(fenetre, width=LARGEUR, height=HAUTEUR,
                                 bg=COULEUR_FOND, highlightthickness=0)
    canvas_principal.pack(padx=10, pady=5)
    canvas_principal.bind("<Button-1>", lambda e: voler())

    tk.Button(fenetre, text="🔄 Recommencer", font=("Arial", 12, "bold"),
              bg=COULEUR_SCORE, fg="black", activebackground=COULEUR_SCORE,
              command=bouton_recommencer).pack(pady=5)

    tk.Label(fenetre, text="Espace ou Clic pour voler | R pour recommencer",
             font=("Arial", 10), bg=COULEUR_FOND, fg=COULEUR_INSTRUCTIONS).pack(pady=(0, 10))

    fenetre.bind("<Key>", traiter_clavier)
    fenetre.focus_set()

    initialiser_jeu()
    boucle_jeu()
    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()