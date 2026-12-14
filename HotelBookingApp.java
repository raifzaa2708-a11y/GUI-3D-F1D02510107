import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Aurora Stay Hotel - Sistem Pemesanan Kamar (Java Swing)
 *
 * Cara menjalankan:
 *   javac HotelBookingApp.java
 *   java HotelBookingApp
 *
 * Fitur:
 *  - Layar awal minimalis (welcome screen)
 *  - Form: nama pelanggan, tanggal check-in, lama menginap, jumlah tamu
 *  - Tipe kamar: Single Bed, Double Bed, Family Room (Rp 400.000 - Rp 1.000.000 / malam)
 *  - Paket sarapan (tanpa sarapan / continental / indonesian / american)
 *  - Layanan & fasilitas: spa, salon, gym, kolam renang, taman bermain, cafe
 *  - Ringkasan harga real-time (subtotal, pajak 11%, total)
 *  - Validasi input dan bukti reservasi
 */
public class HotelBookingApp extends JFrame {

    // =====================================================================
    //  PALET WARNA & FONT
    // =====================================================================
    private static final Color BG = new Color(0xFAF7F2);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color INK = new Color(0x2B2B2B);
    private static final Color MUTED = new Color(0x8A8378);
    private static final Color LINE = new Color(0xE6DFD3);
    private static final Color ACCENT = new Color(0xB08D57);
    private static final Color ACCENT_DARK = new Color(0x8C6D3F);
    private static final Color SELECTED_BG = new Color(0xFFF9EE);

    private static final Font F_BODY = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font F_BOLD = new Font("SansSerif", Font.BOLD, 13);
    private static final Font F_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font F_SECTION = new Font("Serif", Font.BOLD, 20);
    private static final Font F_PAGE_TITLE = new Font("Serif", Font.BOLD, 32);
    private static final Font F_HERO = new Font("Serif", Font.PLAIN, 56);

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_SHORT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", LOCALE_ID);
    private static final DateTimeFormatter DATE_LONG = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", LOCALE_ID);

    private static final double TAX_RATE = 0.11;
    private static final String CARD_WELCOME = "welcome";
    private static final String CARD_BOOKING = "booking";

    // =====================================================================
    //  DATA: TIPE KAMAR, PAKET SARAPAN, FASILITAS
    // =====================================================================
    private enum RoomType {
        SINGLE("Single Bed", 400000L, 2,
                "1 tempat tidur single, 18 m\u00B2, AC, TV, Wi-Fi. Cocok untuk solo traveler."),
        DOUBLE("Double Bed", 650000L, 3,
                "1 tempat tidur king, 26 m\u00B2, balkon, bathtub. Nyaman untuk pasangan."),
        FAMILY("Family Room", 1000000L, 6,
                "2 tempat tidur + sofa bed, 42 m\u00B2, ruang keluarga. Ideal untuk keluarga.");

        final String label;
        final long price;
        final int capacity;
        final String desc;

        RoomType(String label, long price, int capacity, String desc) {
            this.label = label;
            this.price = price;
            this.capacity = capacity;
            this.desc = desc;
        }
    }

    private enum BreakfastPackage {
        NONE("Tanpa Sarapan", 0L, "tidak termasuk sarapan"),
        CONTINENTAL("Continental", 75000L, "roti, telur, buah, kopi/teh"),
        INDONESIAN("Indonesian", 95000L, "nasi goreng, soto, kopi/teh"),
        AMERICAN("American", 125000L, "pancake, bacon, telur, jus");

        final String label;
        final long price;
        final String desc;

        BreakfastPackage(String label, long price, String desc) {
            this.label = label;
            this.price = price;
            this.desc = desc;
        }
    }

    private enum Facility {
        SPA("Spa", 250000L, "Massage dan aromaterapi 60 menit"),
        SALON("Salon", 175000L, "Potong rambut, creambath, styling"),
        GYM("Gym", 50000L, "Fitness center, buka 06.00 - 22.00"),
        POOL("Kolam Renang", 40000L, "Infinity pool, handuk disediakan"),
        PLAYGROUND("Taman Bermain", 30000L, "Area bermain anak dengan pengawas"),
        CAFE("Cafe", 100000L, "Voucher makan dan minum Aurora Cafe");

        final String label;
        final long price;
        final String desc;

        Facility(String label, long price, String desc) {
            this.label = label;
            this.price = price;
            this.desc = desc;
        }
    }

    // =====================================================================
    //  KOMPONEN UTAMA
    // =====================================================================
    private final CardLayout cardLayout = new CardLayout();
    private JPanel root;

    private JTextField nameField;
    private SpinnerDateModel dateModel;
    private JSpinner dateSpinner;
    private SpinnerNumberModel nightsModel;
    private JSpinner nightsSpinner;
    private SpinnerNumberModel guestModel;
    private JSpinner guestSpinner;

    private final Map<RoomType, JRadioButton> roomButtons = new EnumMap<RoomType, JRadioButton>(RoomType.class);
    private final Map<RoomType, RoundedPanel> roomCards = new EnumMap<RoomType, RoundedPanel>(RoomType.class);
    private final Map<BreakfastPackage, JRadioButton> breakfastButtons =
            new EnumMap<BreakfastPackage, JRadioButton>(BreakfastPackage.class);
    private final Map<Facility, JCheckBox> facilityBoxes = new EnumMap<Facility, JCheckBox>(Facility.class);

    private JPanel summaryBody;

    // =====================================================================
    //  KONSTRUKTOR
    // =====================================================================
    public HotelBookingApp() {
        super("Aurora Stay Hotel - Sistem Pemesanan Kamar");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        root = new JPanel(cardLayout);
        root.add(buildWelcome(), CARD_WELCOME);
        root.add(buildBookingPage(), CARD_BOOKING);
        setContentPane(root);

        onRoomChanged(); // set tampilan awal kartu kamar + ringkasan

        setSize(1180, 740);
        setMinimumSize(new Dimension(1020, 660));
        setLocationRelativeTo(null);
        cardLayout.show(root, CARD_WELCOME);
    }

    // =====================================================================
    //  HALAMAN 1: WELCOME
    // =====================================================================
    private JPanel buildWelcome() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, BG, getWidth(), getHeight(), new Color(0xF1E9DC)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(176, 141, 87, 30));
                g2.fillOval(-120, -120, 380, 380);
                g2.fillOval(getWidth() - 260, getHeight() - 260, 420, 420);
                g2.setColor(new Color(95, 122, 107, 24));
                g2.fillOval(getWidth() - 210, -90, 270, 270);
                g2.dispose();
            }
        };

        Map<TextAttribute, Object> attrs = new HashMap<TextAttribute, Object>();
        attrs.put(TextAttribute.TRACKING, 0.3);
        Font spaced = new Font("SansSerif", Font.BOLD, 12).deriveFont(attrs);

        Box box = Box.createVerticalBox();

        JLabel hello = lbl("SELAMAT DATANG DI", spaced, ACCENT);
        hello.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = lbl("Aurora Stay Hotel", F_HERO, INK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel bar = new JPanel();
        bar.setBackground(ACCENT);
        bar.setPreferredSize(new Dimension(56, 3));
        bar.setMaximumSize(new Dimension(56, 3));
        bar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = lbl("Tempat singgah yang tenang di jantung Lombok.", new Font("Serif", Font.ITALIC, 20), MUTED);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = lbl("Pilih kamar, sarapan, dan layanan favorit Anda dalam satu langkah sederhana.", F_BODY, MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        RoundedButton start = new RoundedButton("Mulai Pemesanan", true);
        start.setFont(new Font("SansSerif", Font.BOLD, 15));
        start.setBorder(new EmptyBorder(14, 40, 14, 40));
        start.setAlignmentX(Component.CENTER_ALIGNMENT);
        start.addActionListener(e -> cardLayout.show(root, CARD_BOOKING));

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 44, 0));
        stats.setOpaque(false);
        stats.add(stat("Rp 400rb - 1jt", "per malam"));
        stats.add(stat("3 Tipe Kamar", "Single | Double | Family"));
        stats.add(stat("6 Fasilitas", "Spa, Gym, Cafe & lainnya"));

        box.add(hello);
        box.add(Box.createVerticalStrut(14));
        box.add(title);
        box.add(Box.createVerticalStrut(16));
        box.add(bar);
        box.add(Box.createVerticalStrut(18));
        box.add(tagline);
        box.add(Box.createVerticalStrut(8));
        box.add(sub);
        box.add(Box.createVerticalStrut(36));
        box.add(start);
        box.add(Box.createVerticalStrut(56));
        box.add(stats);

        p.add(box);
        return p;
    }

    private JPanel stat(String big, String small) {
        Box b = Box.createVerticalBox();
        JLabel l1 = lbl(big, new Font("Serif", Font.BOLD, 18), INK);
        JLabel l2 = lbl(small, F_SMALL, MUTED);
        l1.setAlignmentX(Component.CENTER_ALIGNMENT);
        l2.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.add(l1);
        b.add(Box.createVerticalStrut(3));
        b.add(l2);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(b, BorderLayout.CENTER);
        return wrap;
    }

    // =====================================================================
    //  HALAMAN 2: FORM RESERVASI
    // =====================================================================
    private JPanel buildBookingPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        // ---- Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(24, 32, 12, 32));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        JLabel t1 = lbl("Reservasi Kamar", F_PAGE_TITLE, INK);
        JLabel t2 = lbl("Lengkapi data berikut untuk memesan kamar dan layanan Anda.", F_BODY, MUTED);
        t1.setAlignmentX(Component.LEFT_ALIGNMENT);
        t2.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(t1);
        titles.add(Box.createVerticalStrut(4));
        titles.add(t2);

        RoundedButton back = new RoundedButton("Kembali", false);
        back.addActionListener(e -> cardLayout.show(root, CARD_WELCOME));
        JPanel backWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        backWrap.setOpaque(false);
        backWrap.add(back);

        header.add(titles, BorderLayout.WEST);
        header.add(backWrap, BorderLayout.EAST);

        // ---- Form (scrollable)
        ScrollPanel form = new ScrollPanel(new GridBagLayout());
        form.setBackground(BG);
        form.setBorder(new EmptyBorder(4, 32, 24, 12));

        addRow(form, sectionTitle("1. Data Tamu"), 0);
        addRow(form, buildGuestCard(), 10);
        addRow(form, sectionTitle("2. Tipe Kamar"), 24);
        addRow(form, buildRoomRow(), 10);
        addRow(form, sectionTitle("3. Paket Sarapan"), 24);
        addRow(form, buildBreakfastCard(), 10);
        addRow(form, sectionTitle("4. Layanan & Fasilitas"), 24);
        addRow(form, buildFacilityCard(), 10);
        addFiller(form);

        JScrollPane scroll = new JScrollPane(form,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        // ---- Ringkasan (kanan)
        JPanel summary = buildSummary();

        page.add(header, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        page.add(summary, BorderLayout.EAST);
        return page;
    }

    // ---------- Kartu data tamu
    private JPanel buildGuestCard() {
        RoundedPanel c = card();

        nameField = new JTextField();
        styleInput(nameField);
        nameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshSummary();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshSummary();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshSummary();
            }
        });
        addRow(c, labeled("Nama Pelanggan", nameField), 0);

        Date startOfToday = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        dateModel = new SpinnerDateModel(new Date(), startOfToday, null, Calendar.DAY_OF_MONTH);
        dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd / MM / yyyy"));
        styleSpinner(dateSpinner);
        dateSpinner.addChangeListener(e -> refreshSummary());

        nightsModel = new SpinnerNumberModel(1, 1, 30, 1);
        nightsSpinner = new JSpinner(nightsModel);
        styleSpinner(nightsSpinner);
        nightsSpinner.addChangeListener(e -> refreshSummary());

        guestModel = new SpinnerNumberModel(1, 1, RoomType.SINGLE.capacity, 1);
        guestSpinner = new JSpinner(guestModel);
        styleSpinner(guestSpinner);
        guestSpinner.addChangeListener(e -> refreshSummary());

        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setOpaque(false);
        row.add(labeled("Tanggal Check-in", dateSpinner));
        row.add(labeled("Lama Menginap (malam)", nightsSpinner));
        row.add(labeled("Jumlah Tamu", guestSpinner));
        addRow(c, row, 16);

        return c;
    }

    // ---------- Kartu tipe kamar
    private JPanel buildRoomRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setOpaque(false);
        ButtonGroup group = new ButtonGroup();

        for (RoomType t : RoomType.values()) {
            final JRadioButton rb = new JRadioButton(t.label);
            rb.setFont(new Font("SansSerif", Font.BOLD, 15));
            rb.setForeground(INK);
            rb.setOpaque(false);
            rb.setFocusPainted(false);
            rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            rb.addActionListener(e -> onRoomChanged());
            group.add(rb);
            roomButtons.put(t, rb);

            JLabel desc = new JLabel("<html><div style='width:130px'>" + t.desc
                    + "<br><br>Maks. " + t.capacity + " tamu</div></html>");
            desc.setFont(F_SMALL);
            desc.setForeground(MUTED);
            desc.setVerticalAlignment(SwingConstants.TOP);

            JLabel price = lbl(rp(t.price) + " / malam", F_BOLD, ACCENT_DARK);

            RoundedPanel cardPanel = new RoundedPanel(18, CARD_BG, LINE);
            cardPanel.setLayout(new BorderLayout(0, 8));
            cardPanel.setBorder(new EmptyBorder(14, 16, 14, 16));
            cardPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            cardPanel.add(rb, BorderLayout.NORTH);
            cardPanel.add(desc, BorderLayout.CENTER);
            cardPanel.add(price, BorderLayout.SOUTH);

            MouseAdapter click = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    rb.doClick();
                }
            };
            cardPanel.addMouseListener(click);
            desc.addMouseListener(click);
            price.addMouseListener(click);

            roomCards.put(t, cardPanel);
            row.add(cardPanel);
        }
        roomButtons.get(RoomType.SINGLE).setSelected(true);
        return row;
    }

    // ---------- Kartu sarapan
    private JPanel buildBreakfastCard() {
        RoundedPanel c = card();
        addRow(c, lbl("Harga per orang per malam", F_SMALL, MUTED), 0);

        ButtonGroup group = new ButtonGroup();
        for (BreakfastPackage b : BreakfastPackage.values()) {
            JRadioButton rb = new JRadioButton("<html><b>" + b.label + "</b> <span style='color:#8A8378'>- "
                    + b.desc + "</span></html>");
            rb.setFont(F_BODY);
            rb.setForeground(INK);
            rb.setOpaque(false);
            rb.setFocusPainted(false);
            rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            rb.addActionListener(e -> refreshSummary());
            group.add(rb);
            breakfastButtons.put(b, rb);

            JLabel price = lbl(b.price == 0 ? "Gratis" : rp(b.price), F_BOLD, ACCENT_DARK);

            JPanel line = new JPanel(new BorderLayout(10, 0));
            line.setOpaque(false);
            line.add(rb, BorderLayout.WEST);
            line.add(price, BorderLayout.EAST);
            addRow(c, line, 8);
        }
        breakfastButtons.get(BreakfastPackage.NONE).setSelected(true);
        return c;
    }

    // ---------- Kartu fasilitas
    private JPanel buildFacilityCard() {
        RoundedPanel c = card();
        addRow(c, lbl("Biaya paket sekali pakai per reservasi", F_SMALL, MUTED), 0);

        JPanel grid = new JPanel(new GridLayout(0, 2, 18, 12));
        grid.setOpaque(false);
        for (Facility f : Facility.values()) {
            JCheckBox cb = new JCheckBox("<html><b>" + f.label + "</b><br>"
                    + "<span style='color:#8A8378'>" + f.desc + "</span><br>"
                    + "<span style='color:#8C6D3F'>" + rp(f.price) + "</span></html>");
            cb.setFont(F_BODY);
            cb.setForeground(INK);
            cb.setOpaque(false);
            cb.setFocusPainted(false);
            cb.setVerticalAlignment(SwingConstants.TOP);
            cb.setVerticalTextPosition(SwingConstants.TOP);
            cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            cb.addActionListener(e -> refreshSummary());
            facilityBoxes.put(f, cb);
            grid.add(cb);
        }
        addRow(c, grid, 10);
        return c;
    }

    // =====================================================================
    //  PANEL RINGKASAN (KANAN)
    // =====================================================================
    private JPanel buildSummary() {
        RoundedPanel c = new RoundedPanel(24, CARD_BG, LINE);
        c.setLayout(new BorderLayout(0, 14));
        c.setBorder(new EmptyBorder(22, 22, 22, 22));

        c.add(lbl("Ringkasan Pesanan", F_SECTION, INK), BorderLayout.NORTH);

        ScrollPanel body = new ScrollPanel(new GridBagLayout());
        body.setOpaque(false);
        summaryBody = body;
        JScrollPane sp = new JScrollPane(body,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        c.add(sp, BorderLayout.CENTER);

        RoundedButton confirm = new RoundedButton("Konfirmasi Pesanan", true);
        confirm.addActionListener(e -> confirmBooking());
        RoundedButton reset = new RoundedButton("Reset Form", false);
        reset.addActionListener(e -> resetForm());
        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 10));
        buttons.setOpaque(false);
        buttons.add(confirm);
        buttons.add(reset);
        c.add(buttons, BorderLayout.SOUTH);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(4, 12, 28, 32));
        wrap.setPreferredSize(new Dimension(390, 0));
        wrap.add(c, BorderLayout.CENTER);
        return wrap;
    }

    private void refreshSummary() {
        if (summaryBody == null || dateModel == null || nightsModel == null || guestModel == null) {
            return;
        }
        summaryBody.removeAll();

        RoomType room = selectedRoom();
        BreakfastPackage bf = selectedBreakfast();
        int nights = getNights();
        int guests = getGuests();
        LocalDate in = getCheckIn();
        LocalDate out = in.plusDays(nights);
        String name = nameField.getText().trim();

        addRow(summaryBody, infoRow("Nama Tamu", name.isEmpty() ? "-" : shorten(name, 20), false), 0);
        addRow(summaryBody, infoRow("Check-in", DATE_SHORT.format(in), false), 8);
        addRow(summaryBody, infoRow("Check-out", DATE_SHORT.format(out), false), 8);
        addRow(summaryBody, infoRow("Jumlah Tamu", guests + " orang", false), 8);
        addRow(summaryBody, divider(), 14);

        addRow(summaryBody, infoRow(room.label + " x " + nights + " malam", rp(roomTotal()), false), 14);
        if (bf.price > 0) {
            addRow(summaryBody, infoRow("Sarapan " + bf.label + " x" + (guests * nights), rp(breakfastTotal()), false), 8);
        } else {
            addRow(summaryBody, infoRow("Sarapan", "Tanpa sarapan", false), 8);
        }

        List<Facility> facilities = selectedFacilities();
        if (facilities.isEmpty()) {
            addRow(summaryBody, infoRow("Layanan & fasilitas", "-", false), 8);
        } else {
            for (Facility f : facilities) {
                addRow(summaryBody, infoRow(f.label, rp(f.price), false), 8);
            }
        }

        addRow(summaryBody, divider(), 14);
        addRow(summaryBody, infoRow("Subtotal", rp(subtotal()), false), 14);
        addRow(summaryBody, infoRow("Pajak & layanan (11%)", rp(tax()), false), 8);

        JPanel totalRow = new JPanel(new BorderLayout(12, 0));
        totalRow.setOpaque(false);
        totalRow.add(lbl("Total", new Font("Serif", Font.BOLD, 18), INK), BorderLayout.WEST);
        JLabel totalValue = lbl(rp(total()), new Font("Serif", Font.BOLD, 22), ACCENT_DARK);
        totalValue.setHorizontalAlignment(SwingConstants.RIGHT);
        totalRow.add(totalValue, BorderLayout.CENTER);
        addRow(summaryBody, totalRow, 16);

        JLabel note = new JLabel("<html><div style='width:250px'>Pembayaran dilakukan di hotel saat check-in. "
                + "Harga sudah termasuk pajak dan layanan.</div></html>");
        note.setFont(F_SMALL);
        note.setForeground(MUTED);
        note.setVerticalAlignment(SwingConstants.TOP);
        note.setBorder(new EmptyBorder(0, 0, 6, 0));
        addRow(summaryBody, note, 12);

        addFiller(summaryBody);
        summaryBody.revalidate();
        summaryBody.repaint();
    }

    // =====================================================================
    //  LOGIKA
    // =====================================================================
    private void onRoomChanged() {
        RoomType r = selectedRoom();
        for (Map.Entry<RoomType, RoundedPanel> e : roomCards.entrySet()) {
            boolean on = e.getKey() == r;
            e.getValue().setColors(on ? SELECTED_BG : CARD_BG, on ? ACCENT : LINE);
        }
        if (guestModel != null) {
            if (guestModel.getNumber().intValue() > r.capacity) {
                guestModel.setValue(Integer.valueOf(r.capacity));
            }
            guestModel.setMaximum(Integer.valueOf(r.capacity));
        }
        refreshSummary();
    }

    private void confirmBooking() {
        try {
            dateSpinner.commitEdit();
            nightsSpinner.commitEdit();
            guestSpinner.commitEdit();
        } catch (ParseException ex) {
            warn("Format tanggal atau angka tidak valid.\nGunakan format tanggal: dd / MM / yyyy.");
            return;
        }

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            warn("Nama pelanggan wajib diisi.");
            nameField.requestFocusInWindow();
            return;
        }
        if (!name.matches("[\\p{L}][\\p{L} .'\\-]*")) {
            warn("Nama hanya boleh berisi huruf, spasi, titik, apostrof, atau tanda hubung.");
            nameField.requestFocusInWindow();
            return;
        }
        if (getCheckIn().isBefore(LocalDate.now())) {
            warn("Tanggal check-in tidak boleh sebelum hari ini.");
            return;
        }
        RoomType room = selectedRoom();
        if (getGuests() > room.capacity) {
            warn("Kapasitas " + room.label + " maksimal " + room.capacity + " tamu.");
            return;
        }

        int ok = JOptionPane.showConfirmDialog(this,
                "Konfirmasi pemesanan atas nama " + name + "\nTotal pembayaran: " + rp(total()) + "\n\nLanjutkan?",
                "Konfirmasi Pesanan", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }

        String code = "AUR-" + (10000 + new Random().nextInt(90000));
        JTextArea ta = new JTextArea(buildReceipt(code, name));
        ta.setEditable(false);
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        ta.setBackground(new Color(0xFFFDF9));
        ta.setBorder(new EmptyBorder(12, 14, 12, 14));
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(540, 470));

        Object[] options = {"Pesanan Baru", "Kembali ke Awal"};
        int choice = JOptionPane.showOptionDialog(this, sp, "Reservasi Berhasil",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
        resetForm();
        if (choice == 1) {
            cardLayout.show(root, CARD_WELCOME);
        }
    }

    private void resetForm() {
        nameField.setText("");
        dateModel.setValue(new Date());
        nightsModel.setValue(Integer.valueOf(1));
        guestModel.setValue(Integer.valueOf(1));
        roomButtons.get(RoomType.SINGLE).setSelected(true);
        breakfastButtons.get(BreakfastPackage.NONE).setSelected(true);
        for (JCheckBox cb : facilityBoxes.values()) {
            cb.setSelected(false);
        }
        onRoomChanged();
    }

    private String buildReceipt(String code, String name) {
        RoomType room = selectedRoom();
        BreakfastPackage bf = selectedBreakfast();
        int nights = getNights();
        int guests = getGuests();
        LocalDate in = getCheckIn();
        LocalDate out = in.plusDays(nights);

        StringBuilder sb = new StringBuilder();
        sb.append(rule('=')).append('\n');
        sb.append(center("AURORA STAY HOTEL")).append('\n');
        sb.append(center("Bukti Reservasi Kamar")).append('\n');
        sb.append(rule('=')).append('\n');
        sb.append(field("Kode Booking", code));
        sb.append(field("Nama Tamu", name));
        sb.append(field("Check-in", DATE_LONG.format(in)));
        sb.append(field("Check-out", DATE_LONG.format(out)));
        sb.append(field("Lama Menginap", nights + " malam"));
        sb.append(field("Jumlah Tamu", guests + " orang"));
        sb.append(rule('-')).append('\n');

        sb.append(row("Kamar " + room.label, rp(roomTotal())));
        sb.append(row("  " + nights + " malam x " + rp(room.price), ""));
        sb.append('\n');

        if (bf.price > 0) {
            sb.append(row("Sarapan " + bf.label, rp(breakfastTotal())));
            sb.append(row("  " + guests + " org x " + nights + " malam x " + rp(bf.price), ""));
        } else {
            sb.append(row("Sarapan", "Tanpa sarapan"));
        }
        sb.append('\n');

        sb.append("Layanan & Fasilitas\n");
        List<Facility> facilities = selectedFacilities();
        if (facilities.isEmpty()) {
            sb.append("  (tidak ada)\n");
        } else {
            for (Facility f : facilities) {
                sb.append(row("  " + f.label, rp(f.price)));
            }
        }
        sb.append(rule('-')).append('\n');
        sb.append(row("Subtotal", rp(subtotal())));
        sb.append(row("Pajak & layanan (11%)", rp(tax())));
        sb.append(rule('=')).append('\n');
        sb.append(row("TOTAL", rp(total())));
        sb.append(rule('=')).append('\n');
        sb.append("Pembayaran dilakukan di hotel saat check-in.\n");
        sb.append("Terima kasih telah memilih Aurora Stay Hotel!\n");
        return sb.toString();
    }

    // ---------- Perhitungan harga
    private RoomType selectedRoom() {
        for (Map.Entry<RoomType, JRadioButton> e : roomButtons.entrySet()) {
            if (e.getValue().isSelected()) {
                return e.getKey();
            }
        }
        return RoomType.SINGLE;
    }

    private BreakfastPackage selectedBreakfast() {
        for (Map.Entry<BreakfastPackage, JRadioButton> e : breakfastButtons.entrySet()) {
            if (e.getValue().isSelected()) {
                return e.getKey();
            }
        }
        return BreakfastPackage.NONE;
    }

    private List<Facility> selectedFacilities() {
        List<Facility> list = new ArrayList<Facility>();
        for (Map.Entry<Facility, JCheckBox> e : facilityBoxes.entrySet()) {
            if (e.getValue().isSelected()) {
                list.add(e.getKey());
            }
        }
        return list;
    }

    private int getNights() {
        return nightsModel.getNumber().intValue();
    }

    private int getGuests() {
        return guestModel.getNumber().intValue();
    }

    private LocalDate getCheckIn() {
        Date d = dateModel.getDate();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private long roomTotal() {
        return selectedRoom().price * getNights();
    }

    private long breakfastTotal() {
        return selectedBreakfast().price * getGuests() * getNights();
    }

    private long facilityTotal() {
        long sum = 0;
        for (Facility f : selectedFacilities()) {
            sum += f.price;
        }
        return sum;
    }

    private long subtotal() {
        return roomTotal() + breakfastTotal() + facilityTotal();
    }

    private long tax() {
        return Math.round(subtotal() * TAX_RATE);
    }

    private long total() {
        return subtotal() + tax();
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Periksa Kembali", JOptionPane.WARNING_MESSAGE);
    }

    // =====================================================================
    //  HELPER UI & FORMAT
    // =====================================================================
    private static String rp(long value) {
        return "Rp " + String.format(Locale.US, "%,d", value).replace(',', '.');
    }

    private static String shorten(String s, int max) {
        return s.length() > max ? s.substring(0, max - 3) + "..." : s;
    }

    private static String rule(char c) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 48; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    private static String center(String s) {
        int pad = Math.max(0, (48 - s.length()) / 2);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++) {
            sb.append(' ');
        }
        return sb.append(s).toString();
    }

    private static String field(String key, String value) {
        return String.format("%-14s: %s\n", key, value);
    }

    private static String row(String left, String right) {
        return String.format("%-32s%16s\n", left, right);
    }

    private static JLabel lbl(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private static JLabel sectionTitle(String text) {
        return lbl(text, F_SECTION, INK);
    }

    private static RoundedPanel card() {
        RoundedPanel c = new RoundedPanel(20, CARD_BG, LINE);
        c.setLayout(new GridBagLayout());
        c.setBorder(new EmptyBorder(18, 20, 18, 20));
        return c;
    }

    private static JPanel labeled(String caption, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(lbl(caption, F_SMALL, MUTED), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static JPanel infoRow(String left, String right, boolean strong) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        JLabel l = lbl(left, F_BODY, strong ? INK : MUTED);
        JLabel r = lbl(right, strong ? F_BOLD : F_BODY, INK);
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(l, BorderLayout.WEST);
        p.add(r, BorderLayout.CENTER);
        return p;
    }

    private static JPanel divider() {
        JPanel d = new JPanel();
        d.setBackground(LINE);
        d.setPreferredSize(new Dimension(1, 1));
        d.setMinimumSize(new Dimension(1, 1));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return d;
    }

    private static void styleInput(final JTextField tf) {
        tf.setFont(F_BODY);
        tf.setForeground(INK);
        tf.setBackground(Color.WHITE);
        tf.setCaretColor(ACCENT_DARK);
        final CompoundBorder normal = new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(8, 10, 8, 10));
        final CompoundBorder focus = new CompoundBorder(new LineBorder(ACCENT, 1, true), new EmptyBorder(8, 10, 8, 10));
        tf.setBorder(normal);
        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                tf.setBorder(focus);
            }

            @Override
            public void focusLost(FocusEvent e) {
                tf.setBorder(normal);
            }
        });
    }

    private static void styleSpinner(JSpinner sp) {
        sp.setBorder(new LineBorder(LINE, 1, true));
        sp.setBackground(Color.WHITE);
        JComponent editor = sp.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setFont(F_BODY);
            tf.setForeground(INK);
            tf.setBackground(Color.WHITE);
            tf.setBorder(new EmptyBorder(8, 8, 8, 8));
            tf.setHorizontalAlignment(JTextField.LEFT);
        }
    }

    /** Menambah komponen ke panel ber-GridBagLayout sebagai baris baru (satu kolom, melebar). */
    private static void addRow(JPanel parent, JComponent c, int topGap) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = parent.getComponentCount();
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.insets = new Insets(topGap, 0, 0, 0);
        parent.add(c, gc);
    }

    /** Pengisi ruang kosong di bawah agar baris tetap rapat di atas. */
    private static void addFiller(JPanel parent) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = parent.getComponentCount();
        gc.weighty = 1.0;
        gc.fill = GridBagConstraints.VERTICAL;
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        parent.add(filler, gc);
    }

    // =====================================================================
    //  KOMPONEN CUSTOM
    // =====================================================================
    /** Panel dengan sudut membulat. */
    private static class RoundedPanel extends JPanel {
        private final int arc;
        private Color fill;
        private Color stroke;

        RoundedPanel(int arc, Color fill, Color stroke) {
            this.arc = arc;
            this.fill = fill;
            this.stroke = stroke;
            setOpaque(false);
        }

        void setColors(Color fill, Color stroke) {
            this.fill = fill;
            this.stroke = stroke;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            if (stroke != null) {
                g2.setColor(stroke);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Tombol bentuk pil (filled atau outline) dengan efek hover. */
    private static class RoundedButton extends JButton {
        private final boolean filled;
        private boolean over;

        RoundedButton(String text, boolean filled) {
            super(text);
            this.filled = filled;
            setFont(F_BOLD);
            setForeground(filled ? Color.WHITE : ACCENT_DARK);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(12, 28, 12, 28));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    over = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    over = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg;
            if (filled) {
                bg = over ? ACCENT_DARK : ACCENT;
            } else {
                bg = over ? new Color(0xF3ECDD) : Color.WHITE;
            }
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            if (!filled) {
                g2.setColor(ACCENT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Panel yang lebarnya mengikuti viewport JScrollPane (tanpa scroll horizontal). */
    private static class ScrollPanel extends JPanel implements Scrollable {
        ScrollPanel(LayoutManager lm) {
            super(lm);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    // =====================================================================
    //  MAIN
    // =====================================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelBookingApp().setVisible(true));
    }
}
