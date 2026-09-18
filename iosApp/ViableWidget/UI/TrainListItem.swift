//
//  TrainListItem.swift
//  ViableWidgetExtension
//
//  Created by Jason Bromfield on 2026-09-17.
//  Copyright © 2026 orgName. All rights reserved.
//

import ComposeApp
import SwiftUI

struct TrainListItem: View {
    let train: Train
    
    var body: some View {
        VStack(alignment: .leading) {
            Text(train.name).font(.subheadline).bold().lineLimit(1)
            if let nextStop = (train.nextStop) {
                Text("Next stop: \(nextStop.name ?? "—-") in \(nextStop.eta?.replacingOccurrences(of: "&mdash;", with: "—") ?? "--")").font(.footnote)
            }
        }
    }
}
