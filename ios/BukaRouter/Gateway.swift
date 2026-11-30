import Foundation
import Darwin

/// Membaca IP gateway (router) dari Wi-Fi yang tersambung.
///
/// Cara utama: membaca tabel routing sistem (sysctl) dan mengambil rute
/// default milik antarmuka Wi-Fi (en0). Header <net/route.h> tidak tersedia
/// di SDK iOS, jadi konstanta dan struktur pesannya ditulis manual di sini.
/// Cadangan: alamat pertama dari subnet Wi-Fi (IP & netmask + 1).
enum Gateway {

    struct Hasil {
        let ip: String
        let dariTabelRouting: Bool
    }

    static func cari() -> Hasil? {
        if let ip = dariTabelRouting() { return Hasil(ip: ip, dariTabelRouting: true) }
        if let ip = dariSubnetWiFi() { return Hasil(ip: ip, dariTabelRouting: false) }
        return nil
    }

    // MARK: - Tabel routing

    private static let NET_RT_FLAGS: Int32 = 2
    private static let RTF_GATEWAY: Int32 = 0x2
    private static let RTAX_MAX = 8
    private static let ukuranRtMsghdr = 92   // sizeof(struct rt_msghdr) di Darwin

    static func dariTabelRouting() -> String? {
        var mib: [Int32] = [CTL_NET, PF_ROUTE, 0, AF_INET, NET_RT_FLAGS, RTF_GATEWAY]
        var panjang = 0
        guard sysctl(&mib, u_int(mib.count), nil, &panjang, nil, 0) == 0, panjang > 0 else { return nil }
        var buf = [UInt8](repeating: 0, count: panjang)
        guard sysctl(&mib, u_int(mib.count), &buf, &panjang, nil, 0) == 0 else { return nil }

        let indeksWiFi = Int(if_nametoindex("en0"))
        var cadangan: String?
        var off = 0

        while off + ukuranRtMsghdr <= panjang {
            let msgLen = Int(baca16(buf, off))
            if msgLen <= 0 || off + msgLen > panjang { break }
            let indeks = Int(baca16(buf, off + 4))
            let addrs = baca32(buf, off + 12)

            var dst: [UInt8]?
            var gw: [UInt8]?
            var p = off + ukuranRtMsghdr
            let akhir = off + msgLen

            for bit in 0..<RTAX_MAX {
                guard addrs & (1 << Int32(bit)) != 0 else { continue }
                guard p < akhir else { break }
                let saLen = Int(buf[p])
                if saLen == 0 {                      // sockaddr kosong = 0.0.0.0
                    if bit == 0 { dst = [0, 0, 0, 0] }
                    p += 4
                    continue
                }
                if bit <= 1, p + 1 < akhir, Int32(buf[p + 1]) == AF_INET {
                    var a = [UInt8](repeating: 0, count: 4)
                    for i in 0..<4 where 4 + i < saLen && p + 4 + i < akhir { a[i] = buf[p + 4 + i] }
                    if bit == 0 { dst = a } else { gw = a }
                }
                p += (saLen + 3) & ~3                // dibulatkan ke kelipatan 4 byte
            }

            if dst == [0, 0, 0, 0], let g = gw, g != [0, 0, 0, 0] {
                let ip = g.map(String.init).joined(separator: ".")
                if indeks == indeksWiFi { return ip }   // rute default Wi-Fi: inilah router
                if cadangan == nil && lokal(g) { cadangan = ip }
            }
            off += msgLen
        }
        return cadangan
    }

    // MARK: - Cadangan dari subnet Wi-Fi

    static func dariSubnetWiFi() -> String? {
        var daftar: UnsafeMutablePointer<ifaddrs>?
        guard getifaddrs(&daftar) == 0, let awal = daftar else { return nil }
        defer { freeifaddrs(daftar) }

        var ptr: UnsafeMutablePointer<ifaddrs>? = awal
        while let ifa = ptr?.pointee {
            defer { ptr = ifa.ifa_next }
            guard String(cString: ifa.ifa_name) == "en0",
                  let addr = ifa.ifa_addr, Int32(addr.pointee.sa_family) == AF_INET,
                  let mask = ifa.ifa_netmask else { continue }
            let ip = addr.withMemoryRebound(to: sockaddr_in.self, capacity: 1) { UInt32(bigEndian: $0.pointee.sin_addr.s_addr) }
            let nm = mask.withMemoryRebound(to: sockaddr_in.self, capacity: 1) { UInt32(bigEndian: $0.pointee.sin_addr.s_addr) }
            let gw = (ip & nm) &+ 1
            return "\(gw >> 24 & 255).\(gw >> 16 & 255).\(gw >> 8 & 255).\(gw & 255)"
        }
        return nil
    }

    // MARK: - Bantuan

    private static func baca16(_ b: [UInt8], _ i: Int) -> UInt16 {
        UInt16(b[i]) | UInt16(b[i + 1]) << 8
    }

    private static func baca32(_ b: [UInt8], _ i: Int) -> Int32 {
        Int32(bitPattern: UInt32(b[i]) | UInt32(b[i + 1]) << 8 | UInt32(b[i + 2]) << 16 | UInt32(b[i + 3]) << 24)
    }

    private static func lokal(_ a: [UInt8]) -> Bool {
        a[0] == 10 || (a[0] == 192 && a[1] == 168) || (a[0] == 172 && (16...31).contains(a[1]))
    }
}
