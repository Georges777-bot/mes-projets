import random
import string
from datetime import datetime


def afficher_bienvenue():
    """Affiche le message de bienvenue au lancement."""
    print("🔐 Bienvenue dans le Générateur de Mot de Passe !")


def demander_longueur():
    """Demande la longueur du mot de passe (entre 8 et 50)."""
    while True:
        try:
            longueur = int(input("\nQuelle longueur ? (minimum 8, maximum 50) : "))
            if 8 <= longueur <= 50:
                return longueur
            else:
                print("Entre un nombre valide entre 8 et 50 !")
        except ValueError:
            print("Entre un nombre valide entre 8 et 50 !")


def demander_options():
    """Demande les options de caractères (majuscules, chiffres, symboles)."""
    print("\nVeux-tu des majuscules ? (o/n) : ", end="")
    avec_majuscules = input().strip().lower() == 'o'

    print("Veux-tu des chiffres ? (o/n) : ", end="")
    avec_chiffres = input().strip().lower() == 'o'

    print("Veux-tu des symboles ? (o/n) exemple : !@#$% : ", end="")
    avec_symboles = input().strip().lower() == 'o'

    return avec_majuscules, avec_chiffres, avec_symboles


def generer_mot_de_passe(longueur, avec_majuscules, avec_chiffres, avec_symboles):
    """Génère un mot de passe aléatoire selon les options choisies."""
    
    # Définir les ensembles de caractères disponibles
    minuscules = string.ascii_lowercase  # a-z (toujours inclus)
    majuscules = string.ascii_uppercase if avec_majuscules else ""
    chiffres = string.digits if avec_chiffres else ""
    symboles = "!@#$%^&*()_+-=[]{}|;:,.<>?" if avec_symboles else ""
    
    # Combiner tous les caractères disponibles
    caracteres_disponibles = minuscules + majuscules + chiffres + symboles
    
    # Vérifier qu'il y a assez de caractères pour la longueur demandée
    if len(caracteres_disponibles) < longueur:
        raise ValueError("Pas assez de types de caractères pour cette longueur !")
    
    # Générer le mot de passe en choisissant aléatoirement des caractères
    mot_de_passe = "".join(random.choice(caracteres_disponibles) for _ in range(longueur))
    
    return mot_de_passe


def evaluer_force_mot_de_passe(mot_de_passe):
    """Évalue la force du mot de passe généré."""
    longueur = len(mot_de_passe)
    a_majuscules = any(c.isupper() for c in mot_de_passe)
    a_chiffres = any(c.isdigit() for c in mot_de_passe)
    a_symboles = any(not c.isalnum() for c in mot_de_passe)
    
    # Critères de force
    if longueur > 16 and a_majuscules and a_chiffres and a_symboles:
        return "Très fort"
    elif 13 <= longueur <= 16 and (a_chiffres or a_symboles):
        return "Fort"
    elif 10 <= longueur <= 12:
        return "Moyen"
    else:
        return "Faible"


def sauvegarder_mot_de_passe(mot_de_passe, dossier_sortie):
    """Sauvegarde le mot de passe dans un fichier avec la date et l'heure."""
    timestamp = datetime.now().strftime("%Y-%m-%d_%H-%M-%S")
    chemin_fichier = f"{dossier_sortie}/mots_de_passe.txt"
    
    with open(chemin_fichier, "a", encoding="utf-8") as fichier:
        contenu = f"[{timestamp}] {mot_de_passe}\n"
        fichier.write(contenu)


def demander_autre_generation():
    """Demande à l'utilisateur s'il veut générer un autre mot de passe."""
    while True:
        reponse = input("\nVeux-tu générer un autre mot de passe ? (o/n) : ").strip().lower()
        if reponse == 'o':
            return True
        elif reponse == 'n':
            return False
        else:
            print("Entre o ou n !")


def main():
    """Fonction principale du générateur de mot de passe."""
    
    # Afficher le message de bienvenue
    afficher_bienvenue()
    
    # Boucle pour générer plusieurs mots de passe si demandé
    continuer = True
    
    while continuer:
        # Demander la longueur du mot de passe
        longueur = demander_longueur()
        
        # Demander les options de caractères
        avec_majuscules, avec_chiffres, avec_symboles = demander_options()
        
        # Générer le mot de passe
        try:
            mot_de_passe = generer_mot_de_passe(longueur, avec_majuscules, avec_chiffres, avec_symboles)
            
            # Afficher le résultat
            print(f"\n✅ Ton mot de passe : {mot_de_passe}")
            
            # Évaluer et afficher la force
            force = evaluer_force_mot_de_passe(mot_de_passe)
            print(f"Et sa force : {force}")
            
            # Sauvegarder le mot de passe
        except ValueError as e:
            print(f"\n⚠️  Erreur : {e}")
        
        # Demander si l'utilisateur veut continuer
        continuer = demander_autre_generation()
    
    # Message de fin
    print("\nMerci !")


if __name__ == "__main__":
    main()
