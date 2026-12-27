#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Casse-Briques en Python avec Tkinter
Contrôles : Souris ou Flèches gauche/droite pour la raquette
            Espace ou Clic pour lancer la balle / Pause
"""

import tkinter as tk

# ==================== VARIABLES GLOBALES ====================

LARGEUR = 600
HAUTEUR = 500

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_RAQUETTE = "#40e0d0"
COULEUR_BALLE = "white"
COULEUR_INSTRUCTIONS = "gray"

# Couleurs des briques, une par ligne
COULEURS_BRIQUES = ["#ff4757", "#ffa502", "#eccc68", "#2ed573", "#40e0d0", "#5352ed"]

LIGNES = 6
COLONNES = 10
LARGEUR_BRIQUE = 54
HAUTEUR_BRIQUE = 22
ESPACE = 4
MARGE_HAUT = 60
MARGE_GAUCHE = (LARGEUR - (COLONNES * (LARGEUR_BRIQUE + ESPACE) - ESPACE)) // 2

RAQUETTE_LARGEUR = 100
RAQUETTE_HAUTEUR = 14
BALLE_RAYON = 8

raquette_x = LARGEUR // 2
balle_x = LARGEUR // 2
balle_y = HAUTEUR - 60
balle_dx = 4
balle_dy = -4

briques = []  # liste de [x, y, couleur, vivante]
score = 0
record = 0
vies = 3
niveau = 1
en_pause = False
jeu_termine = False
gagne = False
balle_lancee = False

fenetre = None
canvas_principal = None
label_score = None

# ==================== INITIALISATION ====================

def creer_briques():
    global briques
    briques = []
    for ligne in range(LIGNES):
        for colonne in range(COLONNES):
            x = MARGE_GAUCHE + colonne * (LARGEUR_BRIQUE + ESPACE)
            y = MARGE_HAUT + ligne * (HAUTEUR_BRIQUE + ESPACE)
            briques.append([x, y, COULEURS_BRIQUES[ligne], True])

def replacer_balle():
    global balle_x, balle_y, balle_dx, balle_dy, balle_lancee
    balle_x = raquette_x
    balle_y = HAUTEUR - 40 - BALLE_RAYON
    vitesse = 3 + niveau  # plus rapide à chaque niveau
    balle_dx = vitesse
    balle_dy = -vitesse
    balle_lancee = False

def initialiser_jeu():
    global score, vies, niveau, en_pause, jeu_termine, gagne, raquette_x
    score = 0
    vies = 3
    niveau = 1
    en_pause = False
    jeu_termine = False
    gagne = False
    raquette_x = LARGEUR // 2
    creer_briques()
    replacer_balle()
    afficher_score()
    dessiner_jeu()

def niveau_suivant():
    global niveau, gagne
    niveau += 1
    gagne = False
    creer_briques()
    replacer_balle()
    afficher_score()
    dessiner_jeu()

# ==================== AFFICHAGE ====================

def afficher_score():
    if label_score:
        coeurs = "❤️" * vies
        label_score.config(text=f"Score : {score} | Record : {record} | Niveau : {niveau} | {coeurs}")

def dessiner_jeu():
    if not canvas_principal:
        return
    canvas_principal.delete("all")

    # Briques
    for x, y, couleur, vivante in briques:
        if vivante:
            canvas_principal.create_rectangle(x, y, x + LARGEUR_BRIQUE, y + HAUTEUR_BRIQUE,
                                              fill=couleur, outline=COULEUR_FOND, width=2)

    # Raquette
    canvas_principal.create_rectangle(
        raquette_x - RAQUETTE_LARGEUR // 2, HAUTEUR - 40,
        raquette_x + RAQUETTE_LARGEUR // 2, HAUTEUR - 40 + RAQUETTE_HAUTEUR,
        fill=COULEUR_RAQUETTE, outline=""
    )

    # Balle
    canvas_principal.create_oval(
        balle_x - BALLE_RAYON, balle_y - BALLE_RAYON,
        balle_x + BALLE_RAYON, balle_y + BALLE_RAYON,
        fill=COULEUR_BALLE, outline=""
    )

    cx, cy = LARGEUR // 2, HAUTEUR // 2
    if jeu_termine:
        canvas_principal.create_text(cx, cy, text=f"💀 Game Over ! Score : {score}",
                                     fill=COULEUR_TITRE, font=("Arial", 18, "bold"))
    elif gagne:
        canvas_principal.create_text(cx, cy, text=f"🏆 Niveau {niveau} terminé !\nEspace pour le niveau {niveau + 1}",
                                     fill=COULEUR_SCORE, font=("Arial", 18, "bold"), justify="center")
    elif en_pause:
        canvas_principal.create_text(cx, cy, text="⏸️ Pause",
                                     fill=COULEUR_TITRE, font=("Arial", 18, "bold"))
    elif not balle_lancee:
        canvas_principal.create_text(cx, cy + 80, text="Clique ou appuie sur Espace pour lancer",
                                     fill=COULEUR_INSTRUCTIONS, font=("Arial", 14))

# ==================== LOGIQUE ====================

def bouger_balle():
    global balle_x, balle_y, balle_dx, balle_dy
    global score, record, vies, jeu_termine, gagne

    if jeu_termine or en_pause or gagne or not balle_lancee:
        return

    balle_x += balle_dx
    balle_y += balle_dy

    # Murs gauche / droite / haut
    if balle_x - BALLE_RAYON <= 0 or balle_x + BALLE_RAYON >= LARGEUR:
        balle_dx = -balle_dx
        balle_x = max(BALLE_RAYON, min(LARGEUR - BALLE_RAYON, balle_x))
    if balle_y - BALLE_RAYON <= 0:
        balle_dy = -balle_dy
        balle_y = BALLE_RAYON

    # Raquette : l'angle dépend d'où la balle touche
    haut_raquette = HAUTEUR - 40
    if (balle_dy > 0 and haut_raquette - BALLE_RAYON <= balle_y <= haut_raquette + RAQUETTE_HAUTEUR
            and raquette_x - RAQUETTE_LARGEUR // 2 - BALLE_RAYON <= balle_x <= raquette_x + RAQUETTE_LARGEUR // 2 + BALLE_RAYON):
        ecart = (balle_x - raquette_x) / (RAQUETTE_LARGEUR // 2)  # -1 à 1
        balle_dx = ecart * 6
        if abs(balle_dx) < 1:
            balle_dx = 1 if balle_dx >= 0 else -1
        balle_dy = -abs(balle_dy)
        balle_y = haut_raquette - BALLE_RAYON

    # Briques
    for brique in briques:
        x, y, couleur, vivante = brique
        if not vivante:
            continue
        if (x - BALLE_RAYON <= balle_x <= x + LARGEUR_BRIQUE + BALLE_RAYON
                and y - BALLE_RAYON <= balle_y <= y + HAUTEUR_BRIQUE + BALLE_RAYON):
            brique[3] = False
            score += 10
            if score > record:
                record = score
            # Rebond vertical ou horizontal selon le côté touché
            if balle_y < y or balle_y > y + HAUTEUR_BRIQUE:
                balle_dy = -balle_dy
            else:
                balle_dx = -balle_dx
            afficher_score()
            break

    # Toutes les briques cassées ?
    if all(not b[3] for b in briques):
        gagne = True

    # Balle perdue en bas
    if balle_y - BALLE_RAYON > HAUTEUR:
        vies -= 1
        afficher_score()
        if vies <= 0:
            jeu_termine = True
        else:
            replacer_balle()

    dessiner_jeu()

def boucle_jeu():
    # Si la balle n'est pas lancée, elle suit la raquette
    global balle_x, balle_y
    if not balle_lancee and not jeu_termine and not gagne:
        balle_x = raquette_x
        balle_y = HAUTEUR - 40 - BALLE_RAYON
        dessiner_jeu()
    bouger_balle()
    fenetre.after(16, boucle_jeu)  # environ 60 images par seconde

# ==================== CONTRÔLES ====================

def bouger_souris(event):
    global raquette_x
    raquette_x = max(RAQUETTE_LARGEUR // 2, min(LARGEUR - RAQUETTE_LARGEUR // 2, event.x))

def traiter_clavier(event):
    global raquette_x, en_pause, balle_lancee
    if event.keysym == "Left":
        raquette_x = max(RAQUETTE_LARGEUR // 2, raquette_x - 25)
    elif event.keysym == "Right":
        raquette_x = min(LARGEUR - RAQUETTE_LARGEUR // 2, raquette_x + 25)
    elif event.keysym == "space":
        action_espace()

def action_espace():
    global en_pause, balle_lancee
    if gagne:
        niveau_suivant()
    elif not balle_lancee and not jeu_termine:
        balle_lancee = True
    elif balle_lancee and not jeu_termine:
        en_pause = not en_pause
        dessiner_jeu()

def clic(event):
    action_espace()

def bouton_recommencer():
    initialiser_jeu()
    fenetre.focus_set()

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, canvas_principal, label_score

    fenetre = tk.Tk()
    fenetre.title("Casse-Briques 🧱")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Casse-Briques 🧱", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    label_score = tk.Label(fenetre, text="", font=("Arial", 14),
                           bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_score.pack(pady=5)

    canvas_principal = tk.Canvas(fenetre, width=LARGEUR, height=HAUTEUR,
                                 bg=COULEUR_FOND, highlightthickness=0)
    canvas_principal.pack(padx=10, pady=5)
    canvas_principal.bind("<Motion>", bouger_souris)
    canvas_principal.bind("<Button-1>", clic)

    tk.Button(fenetre, text="🔄 Recommencer", font=("Arial", 12, "bold"),
              bg=COULEUR_SCORE, fg="black", activebackground=COULEUR_SCORE,
              command=bouton_recommencer).pack(pady=5)

    tk.Label(fenetre, text="Souris ou Flèches pour bouger | Espace / Clic pour lancer et Pause",
             font=("Arial", 10), bg=COULEUR_FOND, fg=COULEUR_INSTRUCTIONS).pack(pady=(0, 10))

    fenetre.bind("<Key>", traiter_clavier)
    fenetre.focus_set()

    initialiser_jeu()
    boucle_jeu()
    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()