import SwiftUI
import UIKit

struct ContentView: View {
    @Environment(\.openURL) private var openURL
    @State private var hasil: Gateway.Hasil?
    @State private var sudahDeteksi = false
    @State private var sudahDibuka = false
    @State private var disalin = false

    private let hijau = Color(red: 0.10, green: 0.76, blue: 0.49)
    private let gelap = Color(red: 0.11, green: 0.14, blue: 0.15)

    var body: some View {
        VStack(spacing: 16) {
            Text("Buka Router")
                .font(.system(size: 32, weight: .bold))
                .frame(maxWidth: .infinity, alignment: .leading)

            VStack(spacing: 8) {
                Text("IP GATEWAY")
                    .font(.caption.weight(.semibold))
                    .foregroundColor(.gray)
                Text(hasil?.ip ?? (sudahDeteksi ? "—" : "…"))
                    .font(.system(size: 40, weight: .bold, design: .monospaced))
                    .foregroundColor(.white)
                    .minimumScaleFactor(0.5)
                    .lineLimit(1)
                Text(status)
                    .font(.footnote)
                    .foregroundColor(Color.white.opacity(0.75))
                    .multilineTextAlignment(.center)
            }
            .padding(24)
            .frame(maxWidth: .infinity)
            .background(RoundedRectangle(cornerRadius: 22).fill(gelap))

            Button(action: buka) {
                Text("Buka Router")
                    .font(.headline)
                    .frame(maxWidth: .infinity, minHeight: 56)
                    .background(RoundedRectangle(cornerRadius: 14).fill(hijau))
                    .foregroundColor(gelap)
            }
            .disabled(hasil == nil)
            .opacity(hasil == nil ? 0.4 : 1)

            Button("Deteksi Ulang") { deteksi(langsungBuka: false) }
                .font(.headline)
                .frame(maxWidth: .infinity, minHeight: 56)
                .overlay(RoundedRectangle(cornerRadius: 14).stroke(Color.gray.opacity(0.35)))

            Button(disalin ? "Disalin ✓" : "Salin Alamat") {
                guard let ip = hasil?.ip else { return }
                UIPasteboard.general.string = "http://\(ip)"
                disalin = true
            }
            .font(.headline)
            .frame(maxWidth: .infinity, minHeight: 56)
            .overlay(RoundedRectangle(cornerRadius: 14).stroke(Color.gray.opacity(0.35)))
            .disabled(hasil == nil)

            Text("Kalau Safari memperingatkan \"tidak aman\", itu wajar untuk halaman router rumahan.")
                .font(.footnote)
                .foregroundColor(.secondary)
                .multilineTextAlignment(.center)

            Spacer()
        }
        .padding(24)
        .onAppear { if !sudahDeteksi { deteksi(langsungBuka: true) } }
    }

    private var status: String {
        guard sudahDeteksi else { return "Mendeteksi…" }
        guard let h = hasil else {
            return "Gateway tidak ditemukan.\nSambungkan ke Wi-Fi router dulu, lalu ketuk Deteksi Ulang."
        }
        return h.dariTabelRouting ? "Gateway dari Wi-Fi yang tersambung" : "Dari subnet Wi-Fi (alamat pertama jaringan)"
    }

    private func deteksi(langsungBuka: Bool) {
        hasil = Gateway.cari()
        sudahDeteksi = true
        disalin = false
        if langsungBuka && !sudahDibuka && hasil != nil { buka() }
    }

    private func buka() {
        guard let ip = hasil?.ip, let url = URL(string: "http://\(ip)") else { return }
        openURL(url)
        sudahDibuka = true
    }
}
