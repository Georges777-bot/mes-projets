"""
Jeu Devine le Nombre - Version Python simple
==============================================
Ce jeu permet de deviner un nombre secret entre 1 et 100.
Le joueur reçoit des indices (plus/moins) pour trouver le nombre.
"""

import random


def afficher_bienvenue():
    """Affiche le message de bienvenue au lancement du jeu."""
    print("🎲 Bienvenue dans Devine le Nombre !")
    print("J'ai choisi un nombre entre 1 et 100, à toi de le deviner.\n")


def choisir_nombre_secret():
    """Choisit un nombre aléatoire entre 1 et 100."""
    return random.randint(1, 100)


def demander_nombre():
    """Demande au joueur de saisir un nombre valide (entre 1 et 100)."""
    while True:
        try:
            saisie = input("Ton choix : ")
            
            # Vérifier si l'entrée est vide ou non numérique
            if not saisie or not saisie.strip():
                print("Entre un nombre valide entre 1 et 100 !\n")
                continue
            
            nombre = int(saisie)
            
            # Vérifier la plage (1 à 100 inclus)
            if nombre < 1 or nombre > 100:
                print("Entre un nombre entre 1 et 100 !\n")
                continue
            
            return nombre
            
        except ValueError:
            # Gérer les erreurs de conversion (ex: "abc", "12.5")
            print("Entre un nombre valide entre 1 et 100 !\n")


def afficher_feedback(nombre_joueur, nombre_secret):
    """Affiche l'indice si le nombre n'est pas trouvé."""
    if nombre_joueur < nombre_secret:
        print("C'est plus ! 🔼")
    else:
        print("C'est moins ! 🔽")


def jouer_partie():
    """Joue une partie complète du jeu."""
    # Choisir le nombre secret
    nombre_secret = choisir_nombre_secret()
    
    # Compteur d'essais
    essais = 0
    
    while True:
        nombre_joueur = demander_nombre()
        essais += 1
        
        afficher_feedback(nombre_joueur, nombre_secret)
        
        if nombre_joueur == nombre_secret:
            print("Bravo ! 🎉 Tu as trouvé en", essais, "essa(s) !\n")
            return essais


def sauvegarder_meilleur_score(essais_actuel):
    """Sauvegarde le meilleur score dans un fichier."""
    chemin_fichier = "meilleur_score.txt"
    
    try:
        # Lire le score actuel si le fichier existe
        with open(chemin_fichier, "r") as f:
            meilleur_score_actuel = int(f.read().strip())
        
        # Mettre à jour seulement si c'est un nouveau record
        if essais_actuel < meilleur_score_actuel:
            with open(chemin_fichier, "w") as f:
                f.write(str(essais_actuel))
            print("Nouveau record ! 🏆")
        
    except FileNotFoundError:
        # Premier score enregistré
        with open(chemin_fichier, "w") as f:
            f.write(str(essais_actuel))


def afficher_meilleur_score():
    """Affiche le meilleur score si le fichier existe."""
    chemin_fichier = "meilleur_score.txt"
    
    try:
        with open(chemin_fichier, "r") as f:
            score = int(f.read().strip())
        print("Meilleur score :", score, "essa(s)\n")
    except (FileNotFoundError, ValueError):
        pass


def demander_rejouer():
    """Demande au joueur s'il veut rejouer."""
    while True:
        reponse = input("Veux-tu rejouer ? (o/n) : ").strip().lower()
        
        if reponse in ["o", "oui"]:
            return True
        elif reponse in ["n", "non"]:
            return False
        else:
            print("Réponds par 'o' pour oui ou 'n' pour non.\n")


def afficher_message_fin():
    """Affiche le message de fin du jeu."""
    print("Merci d'avoir joué !")


def main():
    """Fonction principale du jeu."""
    
    # Affichage du message de bienvenue
    afficher_bienvenue()
    
    # Boucle principale pour les parties
    while True:
        # Afficher le meilleur score au début de chaque partie
        afficher_meilleur_score()
        
        # Jouer la partie et obtenir le nombre d'essais
        essais = jouer_partie()
        
        # Sauvegarder le nouveau record si nécessaire
        sauvegarder_meilleur_score(essais)
        
        # Demander au joueur s'il veut rejouer
        if not demander_rejouer():
            break
    
    # Afficher le message de fin
    afficher_message_fin()


# Lancer le jeu quand on exécute ce script
if __name__ == "__main__":
    main()
