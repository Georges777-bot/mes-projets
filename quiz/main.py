#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Quiz en Python avec Tkinter
15 questions, 15 secondes par question
"""

import tkinter as tk
from random import shuffle

# ==================== VARIABLES GLOBALES ====================

COULEUR_FOND = "#1a1a1a"
COULEUR_TITRE = "white"
COULEUR_SCORE = "#40e0d0"
COULEUR_BOUTON = "#333333"
COULEUR_BONNE = "#2ed573"
COULEUR_MAUVAISE = "#ff4757"
COULEUR_INSTRUCTIONS = "gray"

TEMPS_PAR_QUESTION = 15

# [question, bonne réponse, mauvaise 1, mauvaise 2, mauvaise 3]
QUESTIONS = [
    ["Quelle est la capitale du Cameroun ?", "Yaoundé", "Douala", "Bafoussam", "Garoua"],
    ["Combien de joueurs dans une équipe de foot sur le terrain ?", "11", "9", "10", "12"],
    ["Quelle planète est la plus proche du Soleil ?", "Mercure", "Vénus", "Mars", "Terre"],
    ["Combien font 7 x 8 ?", "56", "54", "63", "48"],
    ["Quel animal est le roi de la savane ?", "Le lion", "L'éléphant", "La girafe", "Le zèbre"],
    ["En quelle année le Cameroun a gagné sa première CAN ?", "1984", "1988", "2000", "2017"],
    ["Quel est le plus grand océan du monde ?", "Le Pacifique", "L'Atlantique", "L'Indien", "L'Arctique"],
    ["Combien de côtés a un hexagone ?", "6", "5", "7", "8"],
    ["Qui a peint la Joconde ?", "Léonard de Vinci", "Picasso", "Van Gogh", "Monet"],
    ["Quel gaz respirent les plantes pour vivre ?", "Le CO2", "L'oxygène", "L'azote", "L'hélium"],
    ["Quelle est la monnaie du Cameroun ?", "Le franc CFA", "Le naira", "Le dinar", "L'euro"],
    ["Combien de minutes dans 2 heures et demie ?", "150", "130", "140", "160"],
    ["Quel est l'animal le plus rapide sur terre ?", "Le guépard", "Le lion", "Le cheval", "L'antilope"],
    ["Dans quel pays se trouve la Tour Eiffel ?", "La France", "La Belgique", "L'Italie", "L'Espagne"],
    ["Combien de continents sur Terre ?", "7", "5", "6", "8"],
    ["Quel organe pompe le sang dans le corps ?", "Le coeur", "Le foie", "Le poumon", "Le rein"],
    ["Quelle couleur obtient-on en mélangeant bleu et jaune ?", "Vert", "Violet", "Orange", "Marron"],
    ["Quel est le plus long fleuve d'Afrique ?", "Le Nil", "Le Congo", "Le Niger", "Le Zambèze"],
    ["Combien font 100 divisé par 4 ?", "25", "20", "30", "40"],
    ["Quel instrument a 6 cordes ?", "La guitare", "Le piano", "La trompette", "Le violon"],
]

questions_partie = []
index_question = 0
score = 0
record = 0
bonnes_reponses = 0
combo = 0
temps_restant = TEMPS_PAR_QUESTION
timer_id = None
repondu = False
bonne_reponse = ""

fenetre = None
label_score = None
label_question = None
label_timer = None
label_message = None
boutons_reponses = []
bouton_start = None

# ==================== LOGIQUE ====================

def afficher_score():
    label_score.config(
        text=f"Score : {score} | Record : {record} | "
             f"Question : {min(index_question + 1, len(questions_partie))}/{len(questions_partie)}"
    )

def demarrer_partie():
    global questions_partie, index_question, score, bonnes_reponses, combo
    questions_partie = QUESTIONS.copy()
    shuffle(questions_partie)
    questions_partie = questions_partie[:15]
    index_question = 0
    score = 0
    bonnes_reponses = 0
    combo = 0
    bouton_start.pack_forget()
    afficher_question()

def afficher_question():
    global temps_restant, repondu, bonne_reponse
    if index_question >= len(questions_partie):
        fin_partie()
        return

    question, bonne, *mauvaises = questions_partie[index_question]
    bonne_reponse = bonne
    reponses = [bonne] + mauvaises
    shuffle(reponses)
    repondu = False
    temps_restant = TEMPS_PAR_QUESTION

    label_question.config(text=question)
    label_message.config(text="")
    for bouton, reponse in zip(boutons_reponses, reponses):
        bouton.config(text=reponse, bg=COULEUR_BOUTON, fg="white", state="normal")
        bouton.pack(pady=4, padx=30, fill="x")

    afficher_score()
    lancer_timer()

def lancer_timer():
    global timer_id
    if timer_id:
        fenetre.after_cancel(timer_id)
    tick()

def tick():
    global temps_restant, timer_id
    if repondu:
        return
    label_timer.config(
        text=f"⏱️ {temps_restant}s",
        fg=COULEUR_MAUVAISE if temps_restant <= 5 else COULEUR_SCORE
    )
    if temps_restant <= 0:
        repondre(None)
        return
    temps_restant -= 1
    timer_id = fenetre.after(1000, tick)

def repondre(choix):
    global score, record, bonnes_reponses, combo, repondu
    if repondu:
        return
    repondu = True

    for bouton in boutons_reponses:
        bouton.config(state="disabled")
        if bouton.cget("text") == bonne_reponse:
            bouton.config(bg=COULEUR_BONNE, fg="black")
        elif bouton.cget("text") == choix:
            bouton.config(bg=COULEUR_MAUVAISE, fg="white")

    if choix == bonne_reponse:
        combo += 1
        bonnes_reponses += 1
        points = 100 + temps_restant * 10 + (combo - 1) * 20
        score += points
        if score > record:
            record = score
        texte = f"✅ Bonne réponse ! +{points} points"
        if combo >= 3:
            texte += f"  🔥 Combo x{combo}"
        label_message.config(text=texte, fg=COULEUR_BONNE)
    else:
        combo = 0
        if choix is None:
            label_message.config(text=f"⏰ Temps écoulé ! C'était : {bonne_reponse}", fg=COULEUR_MAUVAISE)
        else:
            label_message.config(text=f"❌ Raté ! C'était : {bonne_reponse}", fg=COULEUR_MAUVAISE)

    afficher_score()
    fenetre.after(1800, question_suivante)

def question_suivante():
    global index_question
    index_question += 1
    afficher_question()

def fin_partie():
    for bouton in boutons_reponses:
        bouton.pack_forget()
    label_timer.config(text="")
    if bonnes_reponses >= 13:
        niveau = "👑 Génie !"
    elif bonnes_reponses >= 10:
        niveau = "🔥 Excellent !"
    elif bonnes_reponses >= 7:
        niveau = "😎 Pas mal !"
    elif bonnes_reponses >= 4:
        niveau = "🙂 Peut mieux faire"
    else:
        niveau = "🐣 Il faut réviser 😂"
    label_question.config(
        text=f"{niveau}\n\n{bonnes_reponses}/{len(questions_partie)} bonnes réponses\nScore : {score}"
    )
    label_message.config(text="")
    bouton_start.config(text="🔄 Rejouer")
    bouton_start.pack(pady=15)
    afficher_score()

# ==================== FENÊTRE ====================

def creer_fenetre():
    global fenetre, label_score, label_question, label_timer, label_message, bouton_start

    fenetre = tk.Tk()
    fenetre.title("Quiz 🧠")
    fenetre.geometry("550x600")
    fenetre.configure(bg=COULEUR_FOND)
    fenetre.resizable(False, False)

    tk.Label(fenetre, text="Quiz 🧠", font=("Arial", 24, "bold"),
             bg=COULEUR_FOND, fg=COULEUR_TITRE).pack(pady=(10, 0))

    label_score = tk.Label(fenetre, text="15 questions, 15 secondes chacune",
                           font=("Arial", 12), bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_score.pack(pady=5)

    label_timer = tk.Label(fenetre, text="", font=("Arial", 18, "bold"),
                           bg=COULEUR_FOND, fg=COULEUR_SCORE)
    label_timer.pack()

    label_question = tk.Label(
        fenetre, text="Prêt à tester ton cerveau ?\nRéponds vite, plus tu es rapide,\nplus tu gagnes de points !",
        font=("Arial", 16, "bold"), bg=COULEUR_FOND, fg=COULEUR_TITRE,
        wraplength=480, justify="center"
    )
    label_question.pack(pady=25)

    for _ in range(4):
        bouton = tk.Button(
            fenetre, text="", font=("Arial", 13, "bold"),
            bg=COULEUR_BOUTON, fg="white", activebackground="#444444",
            pady=8
        )
        bouton.config(command=lambda b=bouton: repondre(b.cget("text")))
        boutons_reponses.append(bouton)

    label_message = tk.Label(fenetre, text="", font=("Arial", 13, "bold"),
                             bg=COULEUR_FOND, fg=COULEUR_SCORE, wraplength=480)
    label_message.pack(pady=15)

    bouton_start = tk.Button(
        fenetre, text="▶️ Commencer", font=("Arial", 14, "bold"),
        bg=COULEUR_SCORE, fg="black", activebackground="#2bc4b5",
        padx=25, pady=10, command=demarrer_partie
    )
    bouton_start.pack(pady=15)

    fenetre.mainloop()

if __name__ == "__main__":
    creer_fenetre()