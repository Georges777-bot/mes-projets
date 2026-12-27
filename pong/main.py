#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Pong en Python avec Tkinter
Contrôles : Souris ou Flèches haut/bas, Espace pour lancer / Pause
Premier à 10 points gagne
"""

import tkinter as tk

# ==================== VARIABLES GLOBALES ====================

LARGEUR = 700
HAUTEUR = 500

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_JOUEUR = "#40e0d0"
COULEUR_ORDI = "#ff4757"
COULEUR_BALLE = "white"
COULEUR_INSTRUCTIONS = "gray"
COULEUR_LIGNE = "#333333"

RAQUETTE_LARGEUR = 14
RAQUETTE_HAUTEUR = 90
BALLE_RAYON = 9
SCORE_GAGNANT = 10

joueur_y = HAUTEUR // 2
ordi_y = HAUTEUR // 2
balle_x = LARGEUR // 2
balle_y = HAUTEUR // 2
balle_dx = 5
balle_dy = 3

score_joueur = 0
score_ordi = 0
en_pause = False
jeu_termine = False
balle_lancee = False
message = ""

fenetre = None
canvas_principal = None
label_score = None

# ==================== INITIALISATION ====================

def replacer_balle(direction=1):
    global balle_x, balle_y, balle_dx, balle_dy, balle_lancee
    balle_x = LARGEUR // 2
    balle_y = HAUTEUR // 2
    balle_dx = 5 * direction
    balle_dy = 3
    balle_lancee = False

def initialiser_jeu():
    global joueur_y, ordi_y, score_joueur, score_ordi
    global en_pause, jeu_termine, message
    joueur_y = HAUTEUR // 2
    ordi_y = HAUTEUR // 2
    score_joueur = 0
    score_ordi = 0
    en_pause = False
    jeu_termine = False
    message = ""
    replacer_balle(1)
    afficher_score()
    dessiner_jeu()

# ==================== AFFICHAGE ====================

def afficher_score():
    if label_score:
        label_score.config(text=f"Toi : {score_joueur}  |  Ordi : {score_ordi}  |  Premier à {SCORE_GAGNANT}")

def dessiner_jeu():
    if not canvas_principal:
        return
    canvas_principal.delete("all")

    # Ligne du milieu en pointillés
    for y in range(0, HAUTEUR, 30):
        canvas_principal.create_rectangle(LARGEUR // 2 - 2, y, LARGEUR // 2 + 2, y + 18,
                                          fill=COULEUR_LIGNE, outline="")

    # Gros scores en fond
    canvas_principal.create_text(LARGEUR // 4, 60, text=str(score_joueur),
                                 fill=COULEUR_LIGNE, font=("Arial", 50, "bold"))
    canvas_principal.create_text(3 * LARGEUR // 4, 60, text=str(score_ordi),
                                 fill=COULEUR_LIGNE, font=("Arial", 50, "bold"))

    # Raquette joueur, à gauche
    canvas_principal.create_rectangle(
        20, joueur_y - RAQUETTE_HAUTEUR // 2,
        20 + RAQUETTE_LARGEUR, joueur_y + RAQUETTE_HAUTEUR // 2,
        fill=COULEUR_JOUEUR, outline=""
    )

    # Raquette ordi, à droite
    canvas_principal.create_rectangle(
        LARGEUR - 20 - RAQUETTE_LARGEUR, ordi_y - RAQUETTE_HAUTEUR // 2,
        LARGEUR - 20, ordi_y + RAQUETTE_HAUTEUR // 2,
        fill=COULEUR_ORDI, outline=""
    )

    # Balle
    canvas_principal.create_oval(
        balle_x - BALLE_RAYON, balle_y - BALLE_RAYON,
        balle_x + BALLE_RAYON, balle_y + BALLE_RAYON,
        fill=COULEUR_BALLE, outline=""
    )

    cx, cy = LARGEUR // 2, HAUTEUR // 2
    if jeu_termine:
        canvas_principal.create_text(cx, cy, text=message,
                                     fill=COULEUR_SCORE, font=("Arial", 22, "bold"), justify="center")
    elif en_pause:
        canvas_principal.create_text(cx, cy, text="⏸️ Pause",
                                     fill=COULEUR_TITRE, font=("Arial", 18, "bold"))
    elif not balle_lancee:
        texte = message if message else "Clique ou appuie sur Espace pour lancer"
        canvas_principal.create_text(cx, cy + 70, text=texte,
                                     fill=COULEUR_INSTRUCTIONS, font=("Arial", 14))

# ==================== LOGIQUE ====================

def bouger_ordi():
    global ordi_y
    # L'ordi suit la balle, mais pas parfaitement, sinon il est imbattable
    vitesse_ordi = 4.2
    if balle_y > ordi_y + 10:
        ordi_y += vitesse_ordi
    elif balle_y < ordi_y - 10:
        ordi_y -= vitesse_ordi
    ordi_y = max(RAQUETTE_HAUTEUR // 2, min(HAUTEUR - RAQUETTE_HAUTEUR // 2, ordi_y))

def bouger_balle():
    global balle_x, balle_y, balle_dx, balle_dy
    global score_joueur, score_ordi, jeu_termine, message

    if jeu_termine or en_pause or not balle_lancee:
        return

    bouger_ordi()
    balle_x += balle_dx
    balle_y += balle_dy

    # Haut / bas
    if balle_y - BALLE_RAYON <= 0 or balle_y + BALLE_RAYON >= HAUTEUR:
        balle_dy = -balle_dy
        balle_y = max(BALLE_RAYON, min(HAUTEUR - BALLE_RAYON, balle_y))

    # Raquette joueur
    if (balle_dx < 0
            and 20 <= balle_x - BALLE_RAYON <= 20 + RAQUETTE_LARGEUR
            and joueur_y - RAQUETTE_HAUTEUR // 2 - BALLE_RAYON <= balle_y <= joueur_y + RAQUETTE_HAUTEUR // 2 + BALLE_RAYON):
        ecart = (balle_y - joueur_y) / (RAQUETTE_HAUTEUR // 2)
        balle_dx = abs(balle_dx) + 0.3  # accélère à chaque échange
        balle_dy = ecart * 6
        balle_x = 20 + RAQUETTE_LARGEUR + BALLE_RAYON

    # Raquette ordi
    if (balle_dx > 0
            and LARGEUR - 20 - RAQUETTE_LARGEUR <= balle_x + BALLE_RAYON <= LARGEUR - 20
            and ordi_y - RAQUETTE_HAUTEUR // 2 - BALLE_RAYON <= balle_y <= ordi_y + RAQUETTE_HAUTEUR // 2 + BALLE_RAYON):
        ecart = (balle_y - ordi_y) / (RAQUETTE_HAUTEUR // 2)
        balle_dx = -abs(balle_dx) - 0.3
        balle_dy = ecart * 6
        balle_x = LARGEUR - 20 - RAQUETTE_LARGEUR - BALLE_RAYON

    # Point marqué
    if balle_x < 0:
        score_ordi += 1
        message = "Point pour l'ordi ! Espace pour relancer"
        replacer_balle(1)
    elif balle_x > LARGEUR:
        score_joueur += 1
        message = "Point pour toi ! 🔥 Espace pour relancer"
        replacer_balle(-1)
    else:
        dessiner_jeu()
        return

    afficher_score()
    if score_joueur >= SCORE_GAGNANT:
        jeu_termine = True
        message = f"🏆 Tu as gagné {score_joueur} - {score_ordi} !"
    elif score_ordi >= SCORE_GAGNANT:
        jeu_termine = True
        message = f"💀 L'ordi a gagné {score_ordi} - {score_joueur}"
    dessiner_jeu()

def boucle_jeu():
    bouger_balle()
    fenetre.after(16, boucle_jeu)

# ==================== CONTRÔLES ====================

def bouger_souris(event):
    global joueur_y
    joueur_y = max(RAQUETTE_HAUTEUR // 2, min(HAUTEUR - RAQUETTE_HAUTEUR // 2, event.y))
    if not balle_lancee:
        dessiner_jeu()

def action_espace():
    global en_pause, balle_lancee, message
    if jeu_termine:
        return
    if not balle_lancee:
        balle_lancee = True
        message = ""
    else:
        en_pause = not en_pause
    dessiner_jeu()

def traiter_clavier(event):
    global joueur_y
    if event.keysym == "Up":
        joueur_y = max(RAQUETTE_HAUTEUR // 2, joueur_y - 25)
        dessiner_jeu()
    elif event.keysym == "Down":
        joueur_y = min(HAUTEUR - RAQUETTE_HAUTEUR // 2, joueur_y + 25)
        dessiner_jeu()
    elif event.keysym == "space":
        action_espace()

def bouton_recommencer():
    initialiser_jeu()
    fenetre.focus_set()

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, canvas_principal, label_score

    fenetre = tk.Tk()
    fenetre.title("Pong 🏓")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Pong 🏓", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    label_score = tk.Label(fenetre, text="", font=("Arial", 14),
                           bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_score.pack(pady=5)

    canvas_principal = tk.Canvas(fenetre, width=LARGEUR, height=HAUTEUR,
                                 bg=COULEUR_FOND, highlightthickness=0)
    canvas_principal.pack(padx=10, pady=5)
    canvas_principal.bind("<Motion>", bouger_souris)
    canvas_principal.bind("<Button-1>", lambda e: action_espace())

    tk.Button(fenetre, text="🔄 Recommencer", font=("Arial", 12, "bold"),
              bg=COULEUR_SCORE, fg="black", activebackground=COULEUR_SCORE,
              command=bouton_recommencer).pack(pady=5)

    tk.Label(fenetre, text="Souris ou Flèches haut/bas | Espace / Clic pour lancer et Pause",
             font=("Arial", 10), bg=COULEUR_FOND, fg=COULEUR_INSTRUCTIONS).pack(pady=(0, 10))

    fenetre.bind("<Key>", traiter_clavier)
    fenetre.focus_set()

    initialiser_jeu()
    boucle_jeu()
    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()