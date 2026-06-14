//
//  AuthViewModel.swift
//  Align
//

import Foundation
import Combine

class AuthViewModel: ObservableObject {
    @Published var email = ""
    @Published var password = ""
    @Published var name = ""
    @Published var errorMessage: String? = nil
    @Published var isLoading = false
    @Published var isAuthenticated = false
    @Published var resetEmailSent = false
    
    init() {
        if FirebaseService.shared.currentUserEmail != nil {
            self.isAuthenticated = true
        }
    }
    
    func login() {
        guard !email.isEmpty, !password.isEmpty else {
            self.errorMessage = "Please enter email and password."
            return
        }
        isLoading = true
        errorMessage = nil
        
        // Simulating robust login authentication with remote service
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) {
            self.isLoading = false
            if self.password.count < 6 {
                self.errorMessage = "Password security check failed. Minimum 6 characters required."
            } else {
                let generatedId = UUID().uuidString
                FirebaseService.shared.keepSession(email: self.email, userId: generatedId)
                self.isAuthenticated = true
            }
        }
    }
    
    func signup() {
        guard !email.isEmpty, !password.isEmpty, !name.isEmpty else {
            self.errorMessage = "Please fill in all standard identity fields."
            return
        }
        isLoading = true
        errorMessage = nil
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) {
            self.isLoading = false
            if self.password.count < 6 {
                self.errorMessage = "Security code password must be at least 6 characters long."
            } else {
                let generatedId = UUID().uuidString
                FirebaseService.shared.keepSession(email: self.email, userId: generatedId)
                self.isAuthenticated = true
            }
        }
    }
    
    func googleSignIn() {
        isLoading = true
        errorMessage = nil
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            self.isLoading = false
            let rawEmail = "google.user@gmail.com"
            FirebaseService.shared.keepSession(email: rawEmail, userId: UUID().uuidString)
            self.isAuthenticated = true
        }
    }
    
    func resetPassword() {
        guard !email.isEmpty else {
            self.errorMessage = "Please enter an active recovery email address."
            return
        }
        isLoading = true
        errorMessage = nil
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            self.isLoading = false
            self.resetEmailSent = true
        }
    }
    
    func logout() {
        FirebaseService.shared.clearUserDefaults()
        self.isAuthenticated = false
        self.email = ""
        self.password = ""
        self.name = ""
    }
    
    func deleteAccount() {
        isLoading = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            self.isLoading = false
            self.logout()
        }
    }
}
