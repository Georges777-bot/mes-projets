#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Robot en Python avec Tkinter
Flèches ou ZQSD : bouger le robot
Ramasse toutes les batteries pour passer au niveau suivant
"""

import tkinter as tk
from random import randint

# ==================== VARIABLES GLOBALES ====================

COLONNES = 15
LIGNES = 12
TAILLE = 40
LARGEUR = COLONNES * TAILLE
HAUTEUR = LIGNES * TAILLE

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_SOL = "#222222"
COULEUR_MUR = "#5352ed"
COULEUR_INSTRUCTIONS = "gray"

robot_x = 1
robot_y = 1
murs = set()
batteries = set()
score = 0
record = 0
niveau = 1
coups = 0
jeu_termine = False

fenetre = None
canvas_principal = None
label_score = None
label_message = None

# ==================== LOGIQUE ====================

def position_libre():
    while True:
        x = randint(0, COLONNES - 1)
        y = randint(0, LIGNES - 1)
        if (x, y) != (robot_x, robot_y) and (x, y) not in murs and (x, y) not in batteries:
            return (x, y)

def creer_niveau():
    global robot_x, robot_y, murs, batteries, coups
    robot_x, robot_y = 1, 1
    murs = set()
    batteries = set()
    coups = 0

    # Bordures = murs
    for x in range(COLONNES):
        murs.add((x, 0))
        murs.add((x, LIGNES - 1))
    for y in range(LIGNES):
        murs.add((0, y))
        murs.add((COLONNES - 1, y))

    # Murs en plus selon le niveau
    for _ in range(5 + niveau * 3):
        murs.add(position_libre())

    # Batteries à ramasser
    for _ in range(3 + niveau):
        batteries.add(position_libre())

    afficher_score()
    dessiner_jeu()

def initialiser_jeu():
    global score, niveau, jeu_termine
    score = 0
    niveau = 1
    jeu_termine = False
    label_message.config(text="Ramasse toutes les batteries 🔋")
    creer_niveau()

def afficher_score():
    label_score.config(
        text=f"Score : {score} | Record : {record} | "
             f"Niveau : {niveau} | Batteries : {len(batteries)} | Coups : {coups}"
    )

def dessiner_jeu():
    canvas_principal.delete("all")
    for x in range(COLONNES):
        for y in range(LIGNES):
            couleur = COULEUR_MUR if (x, y) in murs else COULEUR_SOL
            canvas_principal.create_rectangle(
                x * TAILLE + 1, y * TAILLE + 1,
                (x + 1) * TAILLE - 1, (y + 1) * TAILLE - 1,
                fill=couleur, outline=COULEUR_FOND
            )
    for x, y in batteries:
        canvas_principal.create_text(
            x * TAILLE + TAILLE // 2, y * TAILLE + TAILLE // 2,
            text="🔋", font=("Arial", 20)
        )
    canvas_principal.create_text(
        robot_x * TAILLE + TAILLE // 2, robot_y * TAILLE + TAILLE // 2,
        text="🤖", font=("Arial", 24)
    )

def bouger(dx, dy):
    global robot_x, robot_y, score, record, niveau, coups
    if jeu_termine:
        return
    nouveau_x = robot_x + dx
    nouveau_y = robot_y + dy

    if (nouveau_x, nouveau_y) in murs:
        label_message.config(text="💥 Aïe ! Un mur !")
        return

    robot_x, robot_y = nouveau_x, nouveau_y
    coups += 1

    if (robot_x, robot_y) in batteries:
        batteries.remove((robot_x, robot_y))
        score += 50
        if score > record:
            record = score
        label_message.config(text=f"🔋 Batterie ramassée ! +50 points")

        if not batteries:
            bonus = max(0, 200 - coups * 2)
            score += bonus
            niveau += 1
            label_message.config(
                text=f"🏆 Niveau terminé ! Bonus rapidité : +{bonus}. Niveau {niveau} !"
            )
            creer_niveau()
            return

    afficher_score()
    dessiner_jeu()

def traiter_clavier(event):
    touches = {
        "Left": (-1, 0), "Right": (1, 0), "Up": (0, -1), "Down": (0, 1),
        "z": (0, -1), "q": (-1, 0), "s": (0, 1), "d": (1, 0),
        "Z": (0, -1), "Q": (-1, 0), "S": (0, 1), "D": (1, 0),
    }
    if event.keysym in touches:
        dx, dy = touches[event.keysym]
        bouger(dx, dy)
    elif event.keysym in ("r", "R"):
        initialiser_jeu()

def bouton_recommencer():
    initialiser_jeu()
    fenetre.focus_set()

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, canvas_principal, label_score, label_message

    fenetre = tk.Tk()
    fenetre.title("Robot 🤖")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Robot 🤖", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    label_score = tk.Label(fenetre, text="", font=("Arial", 12),
                           bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_score.pack(pady=5)

    canvas_principal = tk.Canvas(fenetre, width=LARGEUR, height=HAUTEUR,
                                 bg=COULEUR_FOND, highlightthickness=0)
    canvas_principal.pack(padx=10, pady=5)

    label_message = tk.Label(fenetre, text="", font=("Arial", 12, "bold"),
                             bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_message.pack(pady=5)

    tk.Button(fenetre, text="🔄 Recommencer", font=("Arial", 12, "bold"),
              bg=COULEUR_SCORE, fg="black", activebackground="#2bc4b5",
              command=bouton_recommencer).pack(pady=5)

    tk.Label(fenetre, text="Flèches ou ZQSD pour bouger | R pour recommencer",
             font=("Arial", 10), bg=COULEUR_FOND, fg=COULEUR_INSTRUCTIONS).pack(pady=(0, 10))

    fenetre.bind("<Key>", traiter_clavier)
    fenetre.focus_set()

    initialiser_jeu()
    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()