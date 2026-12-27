import tkinter as tk
import random

# Variables du jeu
score_toi = 0
score_ordi = 0
egalites = 0
niveau = "Normal"

# Le coup qui bat chaque coup
bat = {"✊": "✋", "✋": "✌️", "✌️": "✊"}
# Le coup qui perd contre chaque coup
perd_contre = {"✊": "✌️", "✋": "✊", "✌️": "✋"}

fenetre = tk.Tk()
fenetre.title("Pierre - Papier - Ciseaux")
fenetre.geometry("700x600")
fenetre.configure(bg="#1a1a1a")

tk.Label(fenetre, text="Pierre - Papier - Ciseaux", font=("Arial", 26, "bold"), fg="white", bg="#1a1a1a").pack(pady=15)

# Niveaux
cadre_niveaux = tk.Frame(fenetre, bg="#1a1a1a")
cadre_niveaux.pack(pady=5)
boutons_niveau = {}

def changer_niveau(n):
    global niveau
    niveau = n
    for nom, btn in boutons_niveau.items():
        btn.configure(bg="#40e0d0" if nom == n else "#4a4a4a", fg="black" if nom == n else "white")
    if n == "Impossible":
        label_resultat.configure(text="Niveau : Impossible 💀 Bonne chance...")
    else:
        label_resultat.configure(text="Niveau : " + n)

for nom, texte in [("Facile", "Facile 😊"), ("Normal", "Normal 😐"), ("Impossible", "Impossible 💀")]:
    btn = tk.Button(cadre_niveaux, text=texte, font=("Arial", 13), relief=tk.FLAT, padx=12, pady=8, cursor="hand2", command=lambda n=nom: changer_niveau(n))
    btn.pack(side=tk.LEFT, padx=5)
    boutons_niveau[nom] = btn

label_score = tk.Label(fenetre, text="Toi : 0  |  Ordi : 0  |  Égalités : 0", font=("Arial", 15, "bold"), fg="#40e0d0", bg="#1a1a1a")
label_score.pack(pady=15)

# Émojis
cadre_joueurs = tk.Frame(fenetre, bg="#1a1a1a")
cadre_joueurs.pack(pady=10)

cadre_toi = tk.Frame(cadre_joueurs, bg="#1a1a1a")
cadre_toi.pack(side=tk.LEFT, padx=40)
tk.Label(cadre_toi, text="Toi", font=("Arial", 14), fg="#aaaaaa", bg="#1a1a1a").pack()
label_toi = tk.Label(cadre_toi, text="❓", font=("Arial", 60), bg="#1a1a1a")
label_toi.pack()

cadre_ordi = tk.Frame(cadre_joueurs, bg="#1a1a1a")
cadre_ordi.pack(side=tk.LEFT, padx=40)
tk.Label(cadre_ordi, text="Ordi", font=("Arial", 14), fg="#aaaaaa", bg="#1a1a1a").pack()
label_ordi = tk.Label(cadre_ordi, text="❓", font=("Arial", 60), bg="#1a1a1a")
label_ordi.pack()

label_resultat = tk.Label(fenetre, text="Choisis ton coup !", font=("Arial", 16), fg="white", bg="#1a1a1a")
label_resultat.pack(pady=15)

def jouer(coup):
    global score_toi, score_ordi, egalites
    if niveau == "Impossible":
        coup_ordi = bat[coup]
    elif niveau == "Facile" and random.random() < 0.7:
        coup_ordi = perd_contre[coup]
    else:
        coup_ordi = random.choice(["✊", "✋", "✌️"])

    label_toi.configure(text=coup)
    label_ordi.configure(text=coup_ordi)

    if coup == coup_ordi:
        egalites += 1
        label_resultat.configure(text="Égalité ! 🤝")
    elif bat[coup_ordi] == coup:
        score_toi += 1
        label_resultat.configure(text="Tu gagnes ! 🎉")
    else:
        score_ordi += 1
        label_resultat.configure(text="Tu perds ! 😢")

    label_score.configure(text=f"Toi : {score_toi}  |  Ordi : {score_ordi}  |  Égalités : {egalites}")

cadre_boutons = tk.Frame(fenetre, bg="#1a1a1a")
cadre_boutons.pack(pady=10)
for emoji, nom in [("✊", "Pierre"), ("✋", "Papier"), ("✌️", "Ciseaux")]:
    tk.Button(cadre_boutons, text=f"{emoji} {nom}", font=("Arial", 15), bg="#4a4a4a", fg="white", relief=tk.FLAT, padx=15, pady=10, cursor="hand2", command=lambda e=emoji: jouer(e)).pack(side=tk.LEFT, padx=5)

def recommencer():
    global score_toi, score_ordi, egalites
    score_toi = score_ordi = egalites = 0
    label_toi.configure(text="❓")
    label_ordi.configure(text="❓")
    label_resultat.configure(text="Choisis ton coup !")
    label_score.configure(text="Toi : 0  |  Ordi : 0  |  Égalités : 0")

tk.Button(fenetre, text="🔄 Recommencer", font=("Arial", 13, "bold"), bg="#40e0d0", fg="black", relief=tk.FLAT, padx=15, pady=8, cursor="hand2", command=recommencer).pack(pady=10)

changer_niveau("Normal")
label_resultat.configure(text="Choisis ton coup !")
fenetre.mainloop()