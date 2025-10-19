package com.pos.view;

import com.pos.model.Invoice;
import com.pos.model.InvoiceItem;
import com.pos.util.ThemeManager;
import javax.swing.*;
import java.awt.*;
import java.awt.print.*;

public class PrintPreviewDialog extends JDialog implements Printable {
    private JTextArea previewArea = new JTextArea();
    private Invoice invoice;

    public PrintPreviewDialog(JFrame parent, Invoice invoice) {
        super(parent, true);
        this.invoice = invoice;
        setTitle("Invoice Print Preview");
        setSize(600, 800);
        setLocationRelativeTo(parent);
        previewArea.setEditable(false);
        previewArea.setText(generateInvoiceText());
        add(new JScrollPane(previewArea), BorderLayout.CENTER);

        JButton printButton = new JButton("Print");
        printButton.setFont(new Font("Arial", Font.BOLD, 16));
        printButton.addActionListener(e -> printInvoice());
        add(printButton, BorderLayout.SOUTH);

        ThemeManager.updateTheme();
    }

    private String generateInvoiceText() {
        StringBuilder sb = new StringBuilder();
        sb.append("POS Invoice\n");
        sb.append("----------------------------------------\n");
        sb.append("Invoice #: ").append(invoice.getInvoiceNumber()).append("\n");
        sb.append("Date: ").append(invoice.getDate()).append("\n");
        sb.append("Billing Type: ").append(invoice.getBillingType()).append("\n");
        sb.append("Status: ").append(invoice.getStatus()).append("\n");
        sb.append("\nItems:\n");
        sb.append(String.format("%-20s %-10s %-10s %-10s\n", "Name", "Qty", "Price", "Total"));
        for (InvoiceItem item : invoice.getItems()) {
            // Note: Item name requires DB lookup; simplified here
            sb.append(String.format("%-20s %-10d %-10.2f %-10.2f\n",
                    "Item " + item.getItemId(), item.getQuantity(), item.getPrice(), item.getTotal()));
        }
        sb.append("\n");
        sb.append(String.format("Subtotal: %.2f\n", invoice.getSubtotal()));
        sb.append(String.format("Discount: %.2f\n", invoice.getDiscount()));
        sb.append(String.format("Grand Total: %.2f\n", invoice.getGrandTotal()));
        return sb.toString();
    }

    private void printInvoice() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Print error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public int print(Graphics g, PageFormat pf, int page) throws PrinterException {
        if (page > 0) return Printable.NO_SUCH_PAGE;
        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());
        previewArea.printAll(g);
        return Printable.PAGE_EXISTS;
    }
}