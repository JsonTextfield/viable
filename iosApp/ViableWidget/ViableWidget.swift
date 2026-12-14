//
//  ViableWidget.swift
//  ViableWidget
//
//  Created by Jason Bromfield on 2026-09-17.
//  Copyright © 2026 orgName. All rights reserved.
//

import Algorithms
import ComposeApp
import SwiftUI
import WidgetKit

struct Provider: TimelineProvider {
    func placeholder(in context: Context) -> SimpleEntry {
        SimpleEntry(date: Date(), trains: [])
    }

    func getSnapshot(
        in context: Context,
        completion: @escaping (SimpleEntry) -> Void
    ) {
        let widgetHelper: WidgetHelper = WidgetHelper()
        Task {
            let trains: [TrainApiModel] =
                (try? await widgetHelper.trainRepository.getTrains()) ?? []

            let currentDate = Date()

            completion(
                SimpleEntry(
                    date: Date(),
                    trains: trains.filter {
                        $0.toUiModel().nextStop != nil
                    }
                )
            )
        }
    }

    func getTimeline(
        in context: Context,
        completion: @escaping (Timeline<SimpleEntry>) -> Void
    ) {
        let widgetHelper: WidgetHelper = WidgetHelper()
        var entries: [SimpleEntry] = []
        Task {
            let trains: [TrainApiModel] =
                (try? await widgetHelper.trainRepository.getTrains()) ?? []

            // Generate a timeline consisting of five entries an hour apart, starting from the current date.
            let currentDate = Date()
            for hourOffset in 0..<60 {
                let entryDate = Calendar.current.date(
                    byAdding: .minute,
                    value: hourOffset,
                    to: currentDate
                )!
                let entry = SimpleEntry(
                    date: entryDate,
                    trains: trains.filter {
                        $0.toUiModel().nextStop != nil
                    }
                )
                entries.append(entry)
            }

            let timeline = Timeline(entries: entries, policy: .atEnd)
            completion(timeline)
        }
    }

    //    func relevances() async -> WidgetRelevances<Void> {
    //        // Generate a list containing the contexts this widget is relevant in.
    //    }
}

struct SimpleEntry: TimelineEntry {
    let date: Date
    let trains: [TrainApiModel]
}

struct ViableWidgetEntryView: View {
    var entry: Provider.Entry
    @Environment(\.widgetFamily) var widgetFamily: WidgetFamily

    var body: some View {
        let columns = widgetFamily == .systemExtraLarge ? 2 : 1
        let rows =
            switch widgetFamily {
            case .systemSmall: 2
            case .systemMedium: 3
            case .systemLarge, .systemExtraLarge: 6
            case .systemExtraLargePortrait: 10
            default: 1
            }
        Grid(alignment: .topLeading) {
            ForEach(
                entry.trains
                    .chunks(ofCount: columns)
                    .prefix(rows),
                id: \.self.first,
            ) { chunk in
                GridRow(alignment: .center) {
                    ForEach(chunk, id: \.self) { train in
                        TrainListItem(train: train.toUiModel())
                            .frame(
                                maxWidth: .infinity,
                                minHeight: 40,
                                maxHeight: 80,
                                alignment: .topLeading
                            )
                            .padding(.horizontal, 8)
                            .padding(.vertical, 4)
                    }
                }
            }
        }.frame(
            maxWidth: .infinity,
            maxHeight: .infinity,
            alignment: .topLeading
        )
        .padding(.all, 8)
    }
}

@main
struct ViableWidget: Widget {
    let kind: String = "ViableWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: Provider()) { entry in
            ViableWidgetEntryView(entry: entry)
                .containerBackground(.fill.tertiary, for: .widget)
        }
        .contentMarginsDisabled()
    }

    init() {
        KoinKt.doInitKoin()
    }
}
