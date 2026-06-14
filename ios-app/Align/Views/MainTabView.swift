//
//  MainTabView.swift
//  Align
//

import SwiftUI

struct MainTabView: View {
    @State private var selectedTab = 0
    
    // Instantiate all view states once
    @StateObject private var networkingViewModel = NetworkingViewModel()
    @StateObject private var chatViewModel = ChatViewModel()
    @StateObject private var jobViewModel = JobViewModel()
    @StateObject private var profileViewModel = ProfileViewModel()
    
    let backgroundDark = Color(red: 10/255, green: 10/255, blue: 11/255)
    let primaryNeon = Color(red: 195/255, green: 255/255, blue: 46/255)
    
    init() {
        // Customize global Apple tab bar appearance to look flat-black and clean
        let appearance = UITabBarAppearance()
        appearance.configureWithOpaqueBackground()
        appearance.backgroundColor = UIColor(red: 18/255, green: 18/255, blue: 20/255, alpha: 1.0)
        
        UITabBar.appearance().standardAppearance = appearance
        UITabBar.appearance().scrollEdgeAppearance = appearance
    }
    
    var body: some View {
        TabView(selection: $selectedTab) {
            SwipeView(networkingViewModel: networkingViewModel)
                .tabItem {
                    Image(systemName: "square.stack.fill")
                    Text("Swipe")
                }
                .tag(0)
            
            ChatListView(chatViewModel: chatViewModel)
                .tabItem {
                    Image(systemName: "bubble.left.and.bubble.right.fill")
                    Text("Chat")
                }
                .tag(1)
            
            JobsView(jobViewModel: jobViewModel)
                .tabItem {
                    Image(systemName: "briefcase.fill")
                    Text("Jobs")
                }
                .tag(2)
            
            ProfileView(profileViewModel: profileViewModel)
                .tabItem {
                    Image(systemName: "person.fill")
                    Text("Profile")
                }
                .tag(3)
        }
        .accentColor(primaryNeon)
    }
}
