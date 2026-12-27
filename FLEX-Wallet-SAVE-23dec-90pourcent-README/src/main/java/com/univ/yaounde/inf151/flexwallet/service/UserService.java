package com.univ.yaounde.inf151.flexwallet.service;

import com.univ.yaounde.inf151.flexwallet.entity.User;
import com.univ.yaounde.inf151.flexwallet.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final WalletService walletService;

    public UserService(UserRepository userRepository, WalletService walletService) {
        this.userRepository = userRepository;
        this.walletService = walletService;
    }

    /**
     * Crée un nouvel utilisateur.
     * @param fullName Nom complet de l'utilisateur
     * @param emailOrUsername Email ou nom d'utilisateur
     * @param passwordHashOrDemoPin Hash du mot de passe ou PIN de démonstration
     * @return L'objet User créé
     */
    public User createUser(String fullName, String email, String passwordHashOrDemoPin) {
        User user = new User(fullName, email, passwordHashOrDemoPin);
        return userRepository.save(user);
    }

    /**
     * Trouve un utilisateur par son email.
     * @param email Email de l'utilisateur
     * @return L'objet User trouvé (optionnel)
     */
    public java.util.Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Trouve un utilisateur par son ID.
     * @param id L'ID de l'utilisateur
     * @return L'objet User trouvé (optionnel)
     */
    public java.util.Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Enregistre un nouvel utilisateur.
     * @param fullName Nom complet de l'utilisateur
     * @param emailOrUsername Email ou nom d'utilisateur
     * @param pin PIN de l'utilisateur
     * @return L'objet User enregistré
     */
    public User registerUser(String fullName, String emailOrUsername, String pin) {
        // email = email complet si contient @, sinon identifiant
        String email = emailOrUsername;
        String username = emailOrUsername.contains("@") ? emailOrUsername.split("@", 2)[0] : emailOrUsername;
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Un utilisateur avec cet email existe déjà.");
        }
        
        // Créer l'utilisateur avec username initialisé
        User user = new User(fullName, emailOrUsername, pin, username);
        
        // Sauvegarder l'utilisateur dans la base de données
        user = userRepository.save(user);
        Long userId = user.getId();
        
        // Créer les wallets par défaut : XAF, EUR, USD, NGN avec solde 0
        String[] defaultCurrencies = {"XAF", "EUR", "USD", "NGN"};
        for (String currency : defaultCurrencies) {
            walletService.createWallet(userId, currency);
        }
        
        return user;
    }

    /**
     * Authentifie un utilisateur par email et PIN.
     * @param emailOrUsername Email ou nom d'utilisateur
     * @param pin PIN de l'utilisateur
     * @return L'objet User authentifié
     */
    public User freezeUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé."));
        user.setStatus("FROZEN");
        return userRepository.save(user);
    }

    public User unfreezeUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé."));
        user.setStatus("ACTIVE");
        return userRepository.save(user);
    }

    public User login(String emailOrUsername, String pin) {
        User user = findByEmail(emailOrUsername)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé."));
        if (pin == null || !pin.equals(user.getPasswordHashOrDemoPin())) {
            throw new IllegalArgumentException("PIN incorrect.");
        }
        if ("FROZEN".equals(user.getStatus())) {
            throw new IllegalArgumentException("Compte gelé.");
        }
        return user;
    }
}