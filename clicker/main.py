#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Clicker en Python avec Tkinter
Clique, gagne des pièces, achète des améliorations
"""

import tkinter as tk

# ==================== VARIABLES GLOBALES ====================

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_BOUTON = "#40e0d0"
COULEUR_CARTE = "#222222"
COULEUR_INSTRUCTIONS = "gray"
COULEUR_DESACTIVE = "#333333"

pieces = 0
total_gagne = 0
par_clic = 1
par_seconde = 0

# Boutique : nom, emoji, prix de départ, bonus, type ("clic" ou "auto")
BOUTIQUE = [
    ["Doigt renforcé", "👆", 15, 1, "clic"],
    ["Souris gaming", "🖱️", 100, 5, "clic"],
    ["Robot cliqueur", "🤖", 50, 1, "auto"],
    ["Usine à clics", "🏭", 500, 10, "auto"],
    ["Main en or", "✋", 1000, 25, "clic"],
    ["Intelligence artificielle", "🧠", 5000, 100, "auto"],
    ["Machine à voyager dans le temps", "⏰", 25000, 500, "auto"],
]

# Pour chaque objet : [prix actuel, nombre possédé]
etat_boutique = [[objet[2], 0] for objet in BOUTIQUE]

fenetre = None
label_pieces = None
label_stats = None
label_message = None
boutons_boutique = []

# ==================== LOGIQUE ====================

def formater(nombre):
    if nombre >= 1_000_000:
        return f"{nombre / 1_000_000:.1f}M"
    if nombre >= 1_000:
        return f"{nombre / 1_000:.1f}K"
    return str(int(nombre))

def niveau_actuel():
    if total_gagne >= 50000:
        return "👑 Légende du clic"
    if total_gagne >= 10000:
        return "🔥 Maître cliqueur"
    if total_gagne >= 1000:
        return "😎 Cliqueur pro"
    if total_gagne >= 100:
        return "🙂 Cliqueur confirmé"
    return "🐣 Débutant"

def afficher():
    label_pieces.config(text=f"🪙 {formater(pieces)} pièces")
    label_stats.config(
        text=f"{niveau_actuel()}\nPar clic : +{par_clic} | Par seconde : +{par_seconde}"
    )
    # Mettre à jour les boutons de la boutique
    for i, bouton in enumerate(boutons_boutique):
        nom, emoji, _, bonus, type_bonus = BOUTIQUE[i]
        prix, possede = etat_boutique[i]
        if type_bonus == "clic":
            effet = f"+{bonus} / clic"
        else:
            effet = f"+{bonus} / sec"
        bouton.config(
            text=f"{emoji} {nom}  x{possede}\n{effet}  |  Prix : {formater(prix)} 🪙",
            bg=COULEUR_SCORE if pieces >= prix else COULEUR_DESACTIVE,
            fg="black" if pieces >= prix else "gray",
        )

def cliquer():
    global pieces, total_gagne
    pieces += par_clic
    total_gagne += par_clic
    label_message.config(text=f"+{par_clic} 🪙")
    afficher()

def acheter(index):
    global pieces, par_clic, par_seconde
    nom, emoji, _, bonus, type_bonus = BOUTIQUE[index]
    prix, possede = etat_boutique[index]

    if pieces < prix:
        label_message.config(text=f"❌ Pas assez de pièces pour {nom} !")
        return

    pieces -= prix
    if type_bonus == "clic":
        par_clic += bonus
    else:
        par_seconde += bonus

    # Le prix augmente de 50% à chaque achat
    etat_boutique[index][0] = int(prix * 1.5)
    etat_boutique[index][1] = possede + 1
    label_message.config(text=f"✅ {emoji} {nom} acheté !")
    afficher()

def boucle_auto():
    global pieces, total_gagne
    if par_seconde > 0:
        pieces += par_seconde
        total_gagne += par_seconde
        afficher()
    fenetre.after(1000, boucle_auto)

def recommencer():
    global pieces, total_gagne, par_clic, par_seconde, etat_boutique
    pieces = 0
    total_gagne = 0
    par_clic = 1
    par_seconde = 0
    etat_boutique = [[objet[2], 0] for objet in BOUTIQUE]
    label_message.config(text="")
    afficher()
    fenetre.focus_set()

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, label_pieces, label_stats, label_message

    fenetre = tk.Tk()
    fenetre.title("Clicker 🖱️")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Clicker 🖱️", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    label_pieces = tk.Label(fenetre, text="", font=("Arial", 22, "bold"),
                            bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_pieces.pack(pady=5)

    label_stats = tk.Label(fenetre, text="", font=("Arial", 12),
                           bg=COULEUR_FOND, fg=COULEUR_INSTRUCTIONS)
    label_stats.pack()

    # Le gros bouton à cliquer
    tk.Button(
        fenetre, text="🪙\nCLIQUE !", font=("Arial", 28, "bold"),
        bg=COULEUR_BOUTON, fg="black", activebackground="#2bc4b5",
        width=12, height=4, command=cliquer
    ).pack(pady=15)

    label_message = tk.Label(fenetre, text="", font=("Arial", 12, "bold"),
                             bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_message.pack()

    tk.Label(fenetre, text="🛒 Boutique", font=("Arial", 16, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 5))

    for i in range(len(BOUTIQUE)):
        bouton = tk.Button(
            fenetre, text="", font=("Arial", 11, "bold"),
            width=42, pady=4,
            command=lambda index=i: acheter(index)
        )
        bouton.pack(pady=2, padx=15)
        boutons_boutique.append(bouton)

    tk.Button(fenetre, text="🔄 Recommencer", font=("Arial", 11, "bold"),
              bg=COULEUR_DESACTIVE, fg="white", activebackground="#444444",
              command=recommencer).pack(pady=10)

    afficher()
    boucle_auto()
    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()