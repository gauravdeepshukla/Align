//
//  AlignApp.swift
//  Align
//

import SwiftUI

@main
struct AlignApp: App {
    @StateObject private var authViewModel = AuthViewModel()
    
    var body: some Scene {
        WindowGroup {
            Group {
                if authViewModel.isAuthenticated {
                    MainTabView()
                        .environmentObject(authViewModel)
                        .transition(.slide)
                } else {
                    LoginView()
                        .environmentObject(authViewModel)
                        .transition(.opacity)
                }
            }
            .animation(.easeInOut, value: authViewModel.isAuthenticated)
        }
    }
}
