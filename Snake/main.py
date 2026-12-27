#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Jeu Snake en Python avec Tkinter
Contrôles : Flèches ou ZQSD pour bouger, Espace pour Pause
"""

import tkinter as tk
from random import randint

# ==================== VARIABLES GLOBALES ====================

TAILLE_CASE = 20
LARGEUR_GRILLE = 30
HAUTEUR_GRILLE = 25

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_SERPENT_CORPS = "#228b22"
COULEUR_POMME = "red"
COULEUR_INSTRUCTIONS = "gray"
COULEUR_GRILLE = "#2a2a2a"

serpent = []
direction = (0, 0)
direction_en_attente = (0, 0)
pomme = None
score = 0
record = 0
vitesse = 120
en_pause = False
jeu_termine = False
commence = False

fenetre = None
canvas_principal = None
label_score = None
boucle_id = None

# ==================== INITIALISATION ====================

def placer_pomme():
    global pomme
    while True:
        x = randint(0, LARGEUR_GRILLE - 1)
        y = randint(0, HAUTEUR_GRILLE - 1)
        if (x, y) not in serpent:
            pomme = (x, y)
            return pomme

def initialiser_jeu():
    global serpent, direction, direction_en_attente, score, vitesse
    global en_pause, jeu_termine, commence

    centre_x = LARGEUR_GRILLE // 2
    centre_y = HAUTEUR_GRILLE // 2

    # Tête en premier : serpent[0]
    serpent = [
        (centre_x + 2, centre_y),
        (centre_x + 1, centre_y),
        (centre_x, centre_y),
        (centre_x - 1, centre_y),
        (centre_x - 2, centre_y),
    ]

    direction = (0, 0)
    direction_en_attente = (0, 0)
    score = 0
    vitesse = 120
    en_pause = False
    jeu_termine = False
    commence = False

    placer_pomme()
    afficher_score()
    dessiner_jeu()

# ==================== AFFICHAGE ====================

def afficher_score():
    if label_score:
        label_score.config(text=f"Score : {score} | Record : {record}")

def dessiner_jeu():
    if not canvas_principal:
        return

    canvas_principal.delete("all")

    # Grille
    for x in range(0, LARGEUR_GRILLE * TAILLE_CASE, TAILLE_CASE):
        canvas_principal.create_line(x, 0, x, HAUTEUR_GRILLE * TAILLE_CASE, fill=COULEUR_GRILLE)
    for y in range(0, HAUTEUR_GRILLE * TAILLE_CASE, TAILLE_CASE):
        canvas_principal.create_line(0, y, LARGEUR_GRILLE * TAILLE_CASE, y, fill=COULEUR_GRILLE)

    # Pomme
    if pomme:
        x, y = pomme
        canvas_principal.create_oval(
            x * TAILLE_CASE + 2, y * TAILLE_CASE + 2,
            (x + 1) * TAILLE_CASE - 2, (y + 1) * TAILLE_CASE - 2,
            fill=COULEUR_POMME, outline=""
        )

    # Serpent : corps puis tête
    for i, (x, y) in enumerate(serpent):
        couleur = COULEUR_SCORE if i == 0 else COULEUR_SERPENT_CORPS
        canvas_principal.create_rectangle(
            x * TAILLE_CASE + 1, y * TAILLE_CASE + 1,
            (x + 1) * TAILLE_CASE - 1, (y + 1) * TAILLE_CASE - 1,
            fill=couleur, outline=""
        )

    # Messages
    cx = LARGEUR_GRILLE * TAILLE_CASE // 2
    cy = HAUTEUR_GRILLE * TAILLE_CASE // 2

    if jeu_termine:
        canvas_principal.create_text(cx, cy, text=f"💀 Game Over ! Score : {score}",
                                     fill=COULEUR_TITRE, font=("Arial", 18, "bold"))
    elif en_pause:
        canvas_principal.create_text(cx, cy, text="⏸️ Pause",
                                     fill=COULEUR_TITRE, font=("Arial", 18, "bold"))
    elif not commence:
        canvas_principal.create_text(cx, cy - 40, text="Appuie sur une flèche pour commencer",
                                     fill=COULEUR_INSTRUCTIONS, font=("Arial", 14))

# ==================== LOGIQUE ====================

def bouger_serpent():
    global score, record, vitesse, jeu_termine, direction

    if jeu_termine or en_pause or not commence:
        return

    direction = direction_en_attente
    x_tete, y_tete = serpent[0]
    nouvelle_tete = (x_tete + direction[0], y_tete + direction[1])

    # Murs
    if not (0 <= nouvelle_tete[0] < LARGEUR_GRILLE and 0 <= nouvelle_tete[1] < HAUTEUR_GRILLE):
        jeu_termine = True
        dessiner_jeu()
        return

    # Corps, sauf la queue qui va bouger si on ne mange pas
    corps_a_verifier = serpent if nouvelle_tete == pomme else serpent[:-1]
    if nouvelle_tete in corps_a_verifier:
        jeu_termine = True
        dessiner_jeu()
        return

    serpent.insert(0, nouvelle_tete)

    if nouvelle_tete == pomme:
        score += 10
        if score > record:
            record = score
        if score % 50 == 0:
            vitesse = max(60, vitesse - 20)
        afficher_score()
        placer_pomme()
    else:
        serpent.pop()

    dessiner_jeu()

def boucle_jeu():
    global boucle_id
    bouger_serpent()
    boucle_id = fenetre.after(vitesse, boucle_jeu)

def changer_direction(nouvelle):
    global direction_en_attente, commence
    if jeu_termine or en_pause:
        return
    # Pas de demi-tour
    if commence and nouvelle == (-direction[0], -direction[1]):
        return
    if nouvelle == (-direction_en_attente[0], -direction_en_attente[1]) and commence:
        return
    direction_en_attente = nouvelle
    commence = True

def traiter_clavier(event):
    global en_pause
    if event.keysym == "space":
        if not jeu_termine and commence:
            en_pause = not en_pause
            dessiner_jeu()
        return

    touches = {
        "Left": (-1, 0), "Right": (1, 0), "Up": (0, -1), "Down": (0, 1),
        "z": (0, -1), "q": (-1, 0), "s": (0, 1), "d": (1, 0),
        "Z": (0, -1), "Q": (-1, 0), "S": (0, 1), "D": (1, 0),
    }
    if event.keysym in touches:
        changer_direction(touches[event.keysym])

def bouton_recommencer():
    initialiser_jeu()
    fenetre.focus_set()

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, canvas_principal, label_score

    fenetre = tk.Tk()
    fenetre.title("Snake 🐍")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Snake 🐍", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    label_score = tk.Label(fenetre, text="Score : 0 | Record : 0",
                           font=("Arial", 16), bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_score.pack(pady=5)

    canvas_principal = tk.Canvas(
        fenetre,
        width=LARGEUR_GRILLE * TAILLE_CASE,
        height=HAUTEUR_GRILLE * TAILLE_CASE,
        bg=COULEUR_FOND, highlightthickness=0
    )
    canvas_principal.pack(padx=10, pady=5)

    tk.Button(fenetre, text="🔄 Recommencer", font=("Arial", 12, "bold"),
              bg=COULEUR_SCORE, fg="black", activebackground=COULEUR_SCORE,
              command=bouton_recommencer).pack(pady=5)

    tk.Label(fenetre, text="Flèches ou ZQSD pour bouger | Espace pour Pause",
             font=("Arial", 10), bg=COULEUR_FOND, fg=COULEUR_INSTRUCTIONS).pack(pady=(0, 10))

    fenetre.bind("<Key>", traiter_clavier)
    fenetre.focus_set()

    initialiser_jeu()
    boucle_jeu()
    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()