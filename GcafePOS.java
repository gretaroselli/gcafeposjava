import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.*;

public class GcafePOS extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private OrderPanel orderPanel;
    
    public GcafePOS() {
        setTitle("Gcafe POS System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(true);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Add screens
        mainPanel.add(new WelcomeScreen(), "welcome");
        orderPanel = new OrderPanel();
        mainPanel.add(orderPanel, "order");
        
        add(mainPanel);
        setVisible(true);
    }
    
    // Welcome Screen
    class WelcomeScreen extends JPanel {
        public WelcomeScreen() {
            setLayout(new BorderLayout());
            setBackground(new Color(101, 67, 33));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            JLabel welcomeLabel = new JLabel("CLICK ANYWHERE TO BEGIN", SwingConstants.CENTER);
            welcomeLabel.setFont(new Font("Arial", Font.BOLD, 48));
            welcomeLabel.setForeground(Color.WHITE);
            
            add(welcomeLabel, BorderLayout.CENTER);
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    cardLayout.show(mainPanel, "order");
                }
            });
        }
    }
    
    // Main Order Panel
    class OrderPanel extends JPanel {
        private ArrayList<OrderItem> currentOrder;
        private JPanel orderListPanel;
        private JLabel totalLabel;
        private JTextField amountPaidField;
        private DecimalFormat df;
        
        public OrderPanel() {
            currentOrder = new ArrayList<>();
            df = new DecimalFormat("0.00");
            setLayout(new BorderLayout(10, 10));
            setBackground(Color.WHITE);
            
            // Top Panel - Title
            JPanel topPanel = new JPanel();
            topPanel.setBackground(new Color(101, 67, 33));
            topPanel.setPreferredSize(new Dimension(0, 80));
            JLabel titleLabel = new JLabel("GCAFE POS SYSTEM");
            titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
            titleLabel.setForeground(Color.WHITE);
            topPanel.add(titleLabel);
            
            // Left Panel - Menu Items
            JPanel menuPanel = createMenuPanel();
            
            // Right Panel - Current Order
            JPanel rightPanel = createOrderPanel();
            
            add(topPanel, BorderLayout.NORTH);
            add(menuPanel, BorderLayout.CENTER);
            add(rightPanel, BorderLayout.EAST);
        }
        
        private JPanel createMenuPanel() {
            JPanel panel = new JPanel(new GridLayout(3, 3, 15, 15));
            panel.setBackground(Color.WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            // Menu items with prices
            String[][] items = {
                {"Espresso", "3.50"},
                {"Cappuccino", "4.50"},
                {"Latte", "4.75"},
                {"Americano", "3.75"},
                {"Mocha", "5.00"},
                {"Croissant", "3.00"},
                {"Muffin", "2.50"},
                {"Sandwich", "6.50"},
                {"Cookie", "2.00"}
            };
            
            for (String[] item : items) {
                panel.add(createMenuItem(item[0], Double.parseDouble(item[1])));
            }
            
            return panel;
        }
        
        private JButton createMenuItem(String name, double price) {
            JButton btn = new JButton();
            btn.setLayout(new BorderLayout());
            btn.setBackground(new Color(139, 69, 19));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createLineBorder(new Color(101, 67, 33), 3));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // Item image placeholder
            JLabel imageLabel = new JLabel();
            imageLabel.setPreferredSize(new Dimension(150, 150));
            imageLabel.setOpaque(true);
            imageLabel.setBackground(new Color(160, 82, 45));
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imageLabel.setIcon(createItemIcon(name));
            
            // Item info
            JPanel infoPanel = new JPanel(new GridLayout(2, 1));
            infoPanel.setBackground(new Color(139, 69, 19));
            JLabel nameLabel = new JLabel(name, SwingConstants.CENTER);
            nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
            nameLabel.setForeground(Color.WHITE);
            JLabel priceLabel = new JLabel("$" + df.format(price), SwingConstants.CENTER);
            priceLabel.setFont(new Font("Arial", Font.BOLD, 16));
            priceLabel.setForeground(new Color(255, 215, 0));
            
            infoPanel.add(nameLabel);
            infoPanel.add(priceLabel);
            
            btn.add(imageLabel, BorderLayout.CENTER);
            btn.add(infoPanel, BorderLayout.SOUTH);
            
            btn.addActionListener(e -> addToOrder(name, price));
            
            return btn;
        }
        
        private ImageIcon createItemIcon(String name) {
            // Create simple colored icon with first letter
            JLabel label = new JLabel(String.valueOf(name.charAt(0)), SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 60));
            label.setForeground(Color.WHITE);
            label.setSize(100, 100);
            return null; // Using background color instead
        }
        
        private JPanel createOrderPanel() {
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setPreferredSize(new Dimension(400, 0));
            panel.setBackground(new Color(245, 245, 245));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            // Current Order Title
            JLabel orderTitle = new JLabel("CURRENT ORDER");
            orderTitle.setFont(new Font("Arial", Font.BOLD, 24));
            orderTitle.setHorizontalAlignment(SwingConstants.CENTER);
            
            // Order list
            orderListPanel = new JPanel();
            orderListPanel.setLayout(new BoxLayout(orderListPanel, BoxLayout.Y_AXIS));
            orderListPanel.setBackground(Color.WHITE);
            JScrollPane scrollPane = new JScrollPane(orderListPanel);
            scrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            
            // Bottom panel with total and payment
            JPanel bottomPanel = new JPanel();
            bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
            bottomPanel.setBackground(new Color(245, 245, 245));
            
            // Total
            totalLabel = new JLabel("TOTAL: $0.00");
            totalLabel.setFont(new Font("Arial", Font.BOLD, 28));
            totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            // Amount paid
            JPanel paymentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            paymentPanel.setBackground(new Color(245, 245, 245));
            JLabel payLabel = new JLabel("Amount Paid: $");
            payLabel.setFont(new Font("Arial", Font.PLAIN, 18));
            amountPaidField = new JTextField(10);
            amountPaidField.setFont(new Font("Arial", Font.PLAIN, 18));
            paymentPanel.add(payLabel);
            paymentPanel.add(amountPaidField);
            
            // Buttons
            JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
            buttonPanel.setBackground(new Color(245, 245, 245));
            buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            
            JButton placeOrderBtn = new JButton("PLACE ORDER");
            placeOrderBtn.setFont(new Font("Arial", Font.BOLD, 18));
            placeOrderBtn.setBackground(new Color(34, 139, 34));
            placeOrderBtn.setForeground(Color.WHITE);
            placeOrderBtn.setFocusPainted(false);
            placeOrderBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            placeOrderBtn.addActionListener(e -> placeOrder());
            
            JButton clearBtn = new JButton("CLEAR ALL");
            clearBtn.setFont(new Font("Arial", Font.BOLD, 18));
            clearBtn.setBackground(new Color(220, 20, 60));
            clearBtn.setForeground(Color.WHITE);
            clearBtn.setFocusPainted(false);
            clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            clearBtn.addActionListener(e -> clearOrder());
            
            buttonPanel.add(placeOrderBtn);
            buttonPanel.add(clearBtn);
            
            bottomPanel.add(Box.createVerticalStrut(10));
            bottomPanel.add(totalLabel);
            bottomPanel.add(Box.createVerticalStrut(10));
            bottomPanel.add(paymentPanel);
            bottomPanel.add(Box.createVerticalStrut(15));
            bottomPanel.add(buttonPanel);
            
            panel.add(orderTitle, BorderLayout.NORTH);
            panel.add(scrollPane, BorderLayout.CENTER);
            panel.add(bottomPanel, BorderLayout.SOUTH);
            
            return panel;
        }
        
        private void addToOrder(String name, double price) {
            // Check if item already exists
            for (OrderItem item : currentOrder) {
                if (item.name.equals(name)) {
                    item.quantity++;
                    updateOrderDisplay();
                    return;
                }
            }
            
            // Add new item
            currentOrder.add(new OrderItem(name, price, 1));
            updateOrderDisplay();
        }
        
        private void updateOrderDisplay() {
            orderListPanel.removeAll();
            double total = 0;
            
            for (OrderItem item : currentOrder) {
                JPanel itemPanel = new JPanel(new BorderLayout(5, 5));
                itemPanel.setBackground(Color.WHITE);
                itemPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
                
                // Item info
                JPanel infoPanel = new JPanel(new GridLayout(2, 1));
                infoPanel.setBackground(Color.WHITE);
                JLabel nameLabel = new JLabel(item.name);
                nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
                JLabel priceLabel = new JLabel("$" + df.format(item.price) + " x " + item.quantity);
                priceLabel.setFont(new Font("Arial", Font.PLAIN, 14));
                infoPanel.add(nameLabel);
                infoPanel.add(priceLabel);
                
                // Quantity controls
                JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                controlPanel.setBackground(Color.WHITE);
                
                JButton minusBtn = new JButton("-");
                minusBtn.setFont(new Font("Arial", Font.BOLD, 16));
                minusBtn.setPreferredSize(new Dimension(45, 30));
                minusBtn.addActionListener(e -> {
                    if (item.quantity > 1) {
                        item.quantity--;
                        updateOrderDisplay();
                    } else {
                        currentOrder.remove(item);
                        updateOrderDisplay();
                    }
                });
                
                JLabel qtyLabel = new JLabel(String.valueOf(item.quantity));
                qtyLabel.setFont(new Font("Arial", Font.BOLD, 16));
                qtyLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                
                JButton plusBtn = new JButton("+");
                plusBtn.setFont(new Font("Arial", Font.BOLD, 16));
                plusBtn.setPreferredSize(new Dimension(45, 30));
                plusBtn.addActionListener(e -> {
                    item.quantity++;
                    updateOrderDisplay();
                });
                
                controlPanel.add(minusBtn);
                controlPanel.add(qtyLabel);
                controlPanel.add(plusBtn);
                
                // Subtotal
                JLabel subtotalLabel = new JLabel("$" + df.format(item.price * item.quantity));
                subtotalLabel.setFont(new Font("Arial", Font.BOLD, 16));
                
                itemPanel.add(infoPanel, BorderLayout.WEST);
                itemPanel.add(controlPanel, BorderLayout.CENTER);
                itemPanel.add(subtotalLabel, BorderLayout.EAST);
                
                orderListPanel.add(itemPanel);
                orderListPanel.add(Box.createVerticalStrut(5));
                
                total += item.price * item.quantity;
            }
            
            totalLabel.setText("TOTAL: $" + df.format(total));
            orderListPanel.revalidate();
            orderListPanel.repaint();
        }
        
        private void placeOrder() {
            if (currentOrder.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No items in order!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double total = currentOrder.stream().mapToDouble(item -> item.price * item.quantity).sum();
            double amountPaid = 0;
            
            try {
                amountPaid = Double.parseDouble(amountPaidField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (amountPaid < total) {
                JOptionPane.showMessageDialog(this, "Insufficient payment!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Show receipt
            showReceipt(total, amountPaid);
        }
        
        private void showReceipt(double total, double amountPaid) {
            ReceiptPanel receiptPanel = new ReceiptPanel(currentOrder, total, amountPaid);
            mainPanel.add(receiptPanel, "receipt");
            cardLayout.show(mainPanel, "receipt");
        }
        
        private void clearOrder() {
            currentOrder.clear();
            amountPaidField.setText("");
            updateOrderDisplay();
        }
    }
    
    // Receipt Panel
    class ReceiptPanel extends JPanel {
        public ReceiptPanel(ArrayList<OrderItem> order, double total, double amountPaid) {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            
            JPanel receiptContainer = new JPanel(new BorderLayout());
            receiptContainer.setBackground(Color.WHITE);
            receiptContainer.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
            
            JTextArea receiptArea = new JTextArea();
            receiptArea.setEditable(false);
            receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
            receiptArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            StringBuilder receipt = new StringBuilder();
            receipt.append("========================================\n");
            receipt.append("           GCAFE POS RECEIPT\n");
            receipt.append("========================================\n\n");
            receipt.append("Date: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n\n");
            receipt.append("----------------------------------------\n");
            receipt.append("Item              Qty    Price   Total\n");
            receipt.append("----------------------------------------\n");
            
            DecimalFormat df = new DecimalFormat("0.00");
            for (OrderItem item : order) {
                receipt.append(String.format("%-16s  %2d   %6s  %6s\n", 
                    item.name, 
                    item.quantity, 
                    "$" + df.format(item.price),
                    "$" + df.format(item.price * item.quantity)));
            }
            
            receipt.append("----------------------------------------\n");
            receipt.append(String.format("TOTAL:%31s\n", "$" + df.format(total)));
            receipt.append(String.format("PAID:%32s\n", "$" + df.format(amountPaid)));
            receipt.append(String.format("CHANGE:%30s\n", "$" + df.format(amountPaid - total)));
            receipt.append("\n========================================\n");
            receipt.append("        THANK YOU FOR YOUR ORDER!\n");
            receipt.append("========================================\n");
            
            receiptArea.setText(receipt.toString());
            
            JScrollPane scrollPane = new JScrollPane(receiptArea);
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(Color.WHITE);
            
            JButton newOrderBtn = new JButton("NEW ORDER");
            newOrderBtn.setFont(new Font("Arial", Font.BOLD, 20));
            newOrderBtn.setPreferredSize(new Dimension(200, 50));
            newOrderBtn.setBackground(new Color(34, 139, 34));
            newOrderBtn.setForeground(Color.WHITE);
            newOrderBtn.setFocusPainted(false);
            newOrderBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            newOrderBtn.addActionListener(e -> {
                orderPanel.clearOrder();
                cardLayout.show(mainPanel, "order");
            });
            
            buttonPanel.add(newOrderBtn);
            
            receiptContainer.add(scrollPane, BorderLayout.CENTER);
            receiptContainer.add(buttonPanel, BorderLayout.SOUTH);
            
            add(receiptContainer, BorderLayout.CENTER);
        }
    }
    
    // Order Item class
    class OrderItem {
        String name;
        double price;
        int quantity;
        
        public OrderItem(String name, double price, int quantity) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GcafePOS());
    }
}