#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Tetris en Python avec Tkinter
Flèches gauche/droite/bas : bouger
Flèche haut : tourner | Espace : chute directe | P : Pause
"""

import tkinter as tk
from random import choice

# ==================== VARIABLES GLOBALES ====================

COLONNES = 10
LIGNES = 20
TAILLE = 28
LARGEUR = COLONNES * TAILLE
HAUTEUR = LIGNES * TAILLE

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_GRILLE = "#2a2a2a"
COULEUR_INSTRUCTIONS = "gray"

# Les 7 pièces, avec leur couleur
PIECES = {
    "I": ([(0,1),(1,1),(2,1),(3,1)], "#40e0d0"),
    "O": ([(1,0),(2,0),(1,1),(2,1)], "#eccc68"),
    "T": ([(1,0),(0,1),(1,1),(2,1)], "#a55eea"),
    "S": ([(1,0),(2,0),(0,1),(1,1)], "#2ed573"),
    "Z": ([(0,0),(1,0),(1,1),(2,1)], "#ff4757"),
    "J": ([(0,0),(0,1),(1,1),(2,1)], "#5352ed"),
    "L": ([(2,0),(0,1),(1,1),(2,1)], "#ffa502"),
}

grille = [[None]*COLONNES for _ in range(LIGNES)]  # None ou une couleur
piece = []          # cases de la pièce actuelle [(x,y), ...]
piece_couleur = ""
piece_x = 3
piece_y = 0
prochaine = None

score = 0
record = 0
lignes_total = 0
niveau = 1
vitesse = 500
en_pause = False
jeu_termine = False
commence = False

fenetre = None
canvas_principal = None
canvas_suivante = None
label_score = None

# ==================== LOGIQUE ====================

def nouvelle_piece():
    global piece, piece_couleur, piece_x, piece_y, prochaine, jeu_termine
    if prochaine is None:
        prochaine = choice(list(PIECES.keys()))
    nom = prochaine
    prochaine = choice(list(PIECES.keys()))
    forme, piece_couleur = PIECES[nom]
    piece = list(forme)
    piece_x = 3
    piece_y = -1
    if collision(piece_x, piece_y, piece):
        jeu_termine = True
    dessiner_suivante()

def collision(px, py, forme):
    for x, y in forme:
        gx, gy = px + x, py + y
        if gx < 0 or gx >= COLONNES or gy >= LIGNES:
            return True
        if gy >= 0 and grille[gy][gx] is not None:
            return True
    return False

def poser_piece():
    global score, record, lignes_total, niveau, vitesse
    for x, y in piece:
        gy = piece_y + y
        if gy < 0:
            continue
        grille[gy][piece_x + x] = piece_couleur

    # Lignes complètes
    lignes_pleines = [i for i in range(LIGNES) if all(c is not None for c in grille[i])]
    for i in lignes_pleines:
        del grille[i]
        grille.insert(0, [None]*COLONNES)

    if lignes_pleines:
        points = {1:100, 2:300, 3:500, 4:800}
        score += points[len(lignes_pleines)] * niveau
        lignes_total += len(lignes_pleines)
        niveau = lignes_total // 10 + 1
        vitesse = max(100, 500 - (niveau - 1) * 50)
        if score > record:
            record = score
        afficher_score()

    nouvelle_piece()

def descendre():
    global piece_y
    if not collision(piece_x, piece_y + 1, piece):
        piece_y += 1
    else:
        poser_piece()

def tourner():
    global piece, piece_x
    # Rotation autour du centre (1,1), sauf le carré O
    tournee = [(2 - y, x) for x, y in piece]
    # On essaie sur place, puis décalé à gauche/droite si ça bloque un mur
    for decalage in (0, -1, 1, -2, 2):
        if not collision(piece_x + decalage, piece_y, tournee):
            piece = tournee
            piece_x += decalage
            return

def chute_directe():
    global piece_y, score
    while not collision(piece_x, piece_y + 1, piece):
        piece_y += 1
        score += 1
    afficher_score()
    poser_piece()

def initialiser_jeu():
    global grille, score, lignes_total, niveau, vitesse
    global en_pause, jeu_termine, commence, prochaine
    grille = [[None]*COLONNES for _ in range(LIGNES)]
    score = 0
    lignes_total = 0
    niveau = 1
    vitesse = 500
    en_pause = False
    jeu_termine = False
    commence = True
    prochaine = None
    nouvelle_piece()
    afficher_score()
    dessiner_jeu()

# ==================== AFFICHAGE ====================

def afficher_score():
    if label_score:
        label_score.config(text=f"Score : {score} | Record : {record}\nLignes : {lignes_total} | Niveau : {niveau}")

def dessiner_case(canvas, x, y, couleur, taille=TAILLE):
    canvas.create_rectangle(x*taille+1, y*taille+1, (x+1)*taille-1, (y+1)*taille-1,
                            fill=couleur, outline=COULEUR_FOND)

def dessiner_suivante():
    if not canvas_suivante or prochaine is None:
        return
    canvas_suivante.delete("all")
    forme, couleur = PIECES[prochaine]
    for x, y in forme:
        dessiner_case(canvas_suivante, x, y, couleur, taille=22)

def dessiner_jeu():
    if not canvas_principal:
        return
    canvas_principal.delete("all")

    for x in range(COLONNES):
        for y in range(LIGNES):
            canvas_principal.create_rectangle(x*TAILLE, y*TAILLE, (x+1)*TAILLE, (y+1)*TAILLE,
                                              fill=COULEUR_FOND, outline=COULEUR_GRILLE)
            if grille[y][x]:
                dessiner_case(canvas_principal, x, y, grille[y][x])

    if commence and not jeu_termine:
        for x, y in piece:
            if piece_y + y >= 0:
                dessiner_case(canvas_principal, piece_x + x, piece_y + y, piece_couleur)

    cx, cy = LARGEUR // 2, HAUTEUR // 2
    if jeu_termine:
        canvas_principal.create_text(cx, cy, text=f"💀 Game Over !\nScore : {score}",
                                     fill=COULEUR_TITRE, font=("Arial", 20, "bold"), justify="center")
    elif en_pause:
        canvas_principal.create_text(cx, cy, text="⏸️ Pause",
                                     fill=COULEUR_TITRE, font=("Arial", 20, "bold"))
    elif not commence:
        canvas_principal.create_text(cx, cy, text="Espace pour commencer",
                                     fill=COULEUR_INSTRUCTIONS, font=("Arial", 14, "bold"))

def boucle_jeu():
    if commence and not en_pause and not jeu_termine:
        descendre()
        dessiner_jeu()
    fenetre.after(vitesse, boucle_jeu)

# ==================== CONTRÔLES ====================

def traiter_clavier(event):
    global piece_x, en_pause
    if event.keysym == "space" and not commence:
        initialiser_jeu()
        return
    if jeu_termine or not commence:
        return
    if event.keysym in ("p", "P"):
        en_pause = not en_pause
    elif en_pause:
        return
    elif event.keysym == "Left" and not collision(piece_x - 1, piece_y, piece):
        piece_x -= 1
    elif event.keysym == "Right" and not collision(piece_x + 1, piece_y, piece):
        piece_x += 1
    elif event.keysym == "Down":
        descendre()
    elif event.keysym == "Up":
        tourner()
    elif event.keysym == "space":
        chute_directe()
    dessiner_jeu()

def bouton_recommencer():
    initialiser_jeu()
    fenetre.focus_set()

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, canvas_principal, canvas_suivante, label_score

    fenetre = tk.Tk()
    fenetre.title("Tetris 🟦")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Tetris 🟦", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    corps = tk.Frame(fenetre, bg=COULEUR_FOND)
    corps.pack(padx=10, pady=5)

    canvas_principal = tk.Canvas(corps, width=LARGEUR, height=HAUTEUR,
                                 bg=COULEUR_FOND, highlightthickness=0)
    canvas_principal.pack(side="left")

    cote = tk.Frame(corps, bg=COULEUR_FOND)
    cote.pack(side="left", padx=(15, 0), anchor="n")

    tk.Label(cote, text="Suivante :", font=("Arial", 12, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack()
    canvas_suivante = tk.Canvas(cote, width=88, height=66,
                                bg=COULEUR_FOND, highlightthickness=0)
    canvas_suivante.pack(pady=5)

    label_score = tk.Label(cote, text="", font=("Arial", 12),
                           bg=COULEUR_FOND, fg=COULEUR_SCORE, justify="left")
    label_score.pack(pady=10)

    tk.Button(cote, text="🔄 Recommencer", font=("Arial", 11, "bold"),
              bg=COULEUR_SCORE, fg="black", activebackground=COULEUR_SCORE,
              command=bouton_recommencer).pack(pady=5)

    tk.Label(fenetre, text="← → ↓ bouger | ↑ tourner | Espace chute | P Pause",
             font=("Arial", 10), bg=COULEUR_FOND, fg=COULEUR_INSTRUCTIONS).pack(pady=(0, 10))

    fenetre.bind("<Key>", traiter_clavier)
    fenetre.focus_set()

    afficher_score()
    dessiner_jeu()
    boucle_jeu()
    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()