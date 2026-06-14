//
//  Message.swift
//  Align
//

import Foundation

struct Message: Identifiable, Codable, Equatable {
    var id: String
    var senderId: String
    var recipientId: String
    var text: String
    var timestamp: Double
    var isSeen: Bool
    
    var date: Date {
        Date(timeIntervalSince1970: timestamp / 1000.0)
    }
}
