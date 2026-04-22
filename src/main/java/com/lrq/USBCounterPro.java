package com.lrq;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.prefs.Preferences;

public class USBCounterPro extends JFrame {
    private int counter = 0;  // 现占有库位的计数值
    private int value1 = 0;   // 总库位的数值

    private JLabel value1Label;       // 总库位显示标签
    private JLabel countLabel;        // 现占有库位显示标签
    private JTextField value1Field;   // 总库位编辑框
    private JTextField counterField;  // 现占有库位编辑框
    private JLabel differenceLabel;   // 剩余库位显示差值

    private JLabel instructionLabel;
    private JButton incrementButton;
    private JButton decrementButton;
    private JButton resetButton;
    private JButton configButton;

    private boolean isValue1Editing = false;   // 总库位是否处于编辑状态
    private boolean isCounterEditing = false;  // 现占有库位是否处于编辑状态

    // 按键映射配置
    private int incrementKeyCode = 0;
    private int decrementKeyCode = 0;
    private String incrementDeviceName = "未设置";
    private String decrementDeviceName = "未设置";

    private Preferences prefs;
    private boolean isLearningMode = false;
    private String learningTarget = null;
    private JPanel value1Panel;
    private JPanel counterPanel;
    private JPanel differencePanel;

    // 自定义颜色
    private final Color INCREMENT_COLOR = new Color(76, 175, 80);
    private final Color DECREMENT_COLOR = new Color(244, 67, 54);
    private final Color RESET_COLOR = new Color(255, 152, 0);
    private final Color CONFIG_COLOR = new Color(33, 150, 243);
    private final Color EDIT_COLOR = new Color(156, 39, 176);
    private final Color DIFFERENCE_COLOR = new Color(63, 81, 181);

    public USBCounterPro() {
        prefs = Preferences.userNodeForPackage(USBCounterPro.class);
        loadConfig();
        setupUI();
        setupKeyListener();
        setupGlobalFocusListener();
    }

    private void loadConfig() {
        incrementKeyCode = prefs.getInt("incrementKey", 0);
        decrementKeyCode = prefs.getInt("decrementKey", 0);
        incrementDeviceName = prefs.get("incrementDevice", "未设置");
        decrementDeviceName = prefs.get("decrementDevice", "未设置");
        value1 = prefs.getInt("value1", 0);
        counter = prefs.getInt("counter", 0);
    }

    private void saveConfig() {
        prefs.putInt("incrementKey", incrementKeyCode);
        prefs.putInt("decrementKey", decrementKeyCode);
        prefs.put("incrementDevice", incrementDeviceName);
        prefs.put("decrementDevice", decrementDeviceName);
        prefs.putInt("value1", value1);
        prefs.putInt("counter", counter);
    }

    private void setupUI() {
        setTitle("USB大按钮计数器 - 专业版");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(245, 245, 245));

        // 三个数值显示区域
        JPanel valuesPanel = createValuesPanel();
        mainPanel.add(valuesPanel, BorderLayout.CENTER);

        // 按钮控制区域
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        // 顶部信息栏
        mainPanel.add(createInfoPanel(), BorderLayout.NORTH);

        add(mainPanel);

        // 添加窗口焦点监听
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                requestFocusInWindow();
            }
        });

        // 窗口关闭时保存数据
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAllValues();
            }
        });
    }

    private JPanel createValuesPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 20));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 总库位：可编辑的数值
        panel.add(createValue1Panel());

        // 现占有库位：可编辑的计数器
        panel.add(createCounterPanel());

        // 剩余库位：差值显示
        panel.add(createDifferencePanel());

        return panel;
    }

    private JPanel createValue1Panel() {
        value1Panel = new JPanel(new GridBagLayout());
        value1Panel.setBackground(Color.WHITE);
        value1Panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));

        // 标题
        JLabel titleLabel = new JLabel("总库位");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(EDIT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // 创建显示标签和编辑框的容器
        JPanel value1DisplayPanel = new JPanel(new CardLayout());
        value1DisplayPanel.setOpaque(false);

        // 显示模式 - JLabel
        value1Label = new JLabel(String.valueOf(value1));
        value1Label.setFont(new Font("Arial", Font.BOLD, 48));
        value1Label.setForeground(EDIT_COLOR);
        value1Label.setHorizontalAlignment(SwingConstants.CENTER);
        value1Label.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 添加点击编辑功能
        value1Label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                startValue1Editing();
            }
        });

        // 编辑模式 - JTextField
        value1Field = new JTextField(String.valueOf(value1));
        value1Field.setFont(new Font("Arial", Font.BOLD, 48));
        value1Field.setHorizontalAlignment(JTextField.CENTER);
        value1Field.setForeground(EDIT_COLOR);
        value1Field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EDIT_COLOR, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // 编辑框焦点监听
        value1Field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                // 失去焦点时结束编辑
                endValue1Editing();
            }
        });

        // 编辑框键盘监听
        value1Field.addActionListener(e -> {
            // 按Enter键结束编辑
            endValue1Editing();
        });

        value1Field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    // 按ESC键取消编辑，恢复原值
                    cancelValue1Editing();
                }
            }
        });

        value1DisplayPanel.add(value1Label, "display");
        value1DisplayPanel.add(value1Field, "edit");

        // 编辑提示
        JLabel editHint = new JLabel("✎ 点击数字直接编辑 | 按Enter确认");
        editHint.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        editHint.setForeground(new Color(150, 150, 150));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        value1Panel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        value1Panel.add(value1DisplayPanel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(5, 10, 10, 10);
        value1Panel.add(editHint, gbc);

        return value1Panel;
    }

    private void startValue1Editing() {
        if (isValue1Editing) return;

        isValue1Editing = true;
        CardLayout cl = (CardLayout) ((JPanel) value1Field.getParent()).getLayout();
        cl.show((JPanel) value1Field.getParent(), "edit");
        value1Field.setText(String.valueOf(value1));
        value1Field.selectAll();
        value1Field.requestFocusInWindow();
    }

    private void endValue1Editing() {
        if (!isValue1Editing) return;

        try {
            String text = value1Field.getText().trim();
            if (text.isEmpty()) {
                value1 = 0;
            } else {
                int newValue = Integer.parseInt(text);
                value1 = newValue;
            }
            value1Label.setText(String.valueOf(value1));
            updateDifference();
            saveConfig();
            showTemporaryMessage("总库位已更新为: " + value1, EDIT_COLOR, 1500);
        } catch (NumberFormatException e) {
            showTemporaryMessage("请输入有效的数字", Color.RED, 1000);
        }

        isValue1Editing = false;
        CardLayout cl = (CardLayout) ((JPanel) value1Field.getParent()).getLayout();
        cl.show((JPanel) value1Field.getParent(), "display");

        // 重新获得窗口焦点以响应USB按钮
        requestFocusInWindow();
    }

    private void cancelValue1Editing() {
        isValue1Editing = false;
        CardLayout cl = (CardLayout) ((JPanel) value1Field.getParent()).getLayout();
        cl.show((JPanel) value1Field.getParent(), "display");
        requestFocusInWindow();
    }

    private JPanel createCounterPanel() {
        counterPanel = new JPanel(new GridBagLayout());
        counterPanel.setBackground(Color.WHITE);
        counterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));

        // 计数器标题
        JLabel titleLabel = new JLabel("现占有库位");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(33, 150, 243));

        // 创建显示标签和编辑框的容器
        JPanel counterDisplayPanel = new JPanel(new CardLayout());
        counterDisplayPanel.setOpaque(false);

        // 显示模式 - JLabel
        countLabel = new JLabel(String.valueOf(counter));
        countLabel.setFont(new Font("Arial", Font.BOLD, 48));
        countLabel.setForeground(new Color(33, 150, 243));
        countLabel.setHorizontalAlignment(SwingConstants.CENTER);
        countLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 添加点击编辑功能
        countLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                startCounterEditing();
            }
        });

        // 编辑模式 - JTextField
        counterField = new JTextField(String.valueOf(counter));
        counterField.setFont(new Font("Arial", Font.BOLD, 48));
        counterField.setHorizontalAlignment(JTextField.CENTER);
        counterField.setForeground(new Color(33, 150, 243));
        counterField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(33, 150, 243), 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // 编辑框焦点监听
        counterField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                // 失去焦点时结束编辑
                endCounterEditing();
            }
        });

        // 编辑框键盘监听
        counterField.addActionListener(e -> {
            // 按Enter键结束编辑
            endCounterEditing();
        });

        counterField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    // 按ESC键取消编辑，恢复原值
                    cancelCounterEditing();
                }
            }
        });

        counterDisplayPanel.add(countLabel, "display");
        counterDisplayPanel.add(counterField, "edit");

        // 操作提示
        JLabel operationHint = new JLabel("↑ USB按钮增减 ↓ | 点击数字直接编辑");
        operationHint.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        operationHint.setForeground(new Color(150, 150, 150));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(5, 10, 5, 10);
        counterPanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        counterPanel.add(counterDisplayPanel, gbc);

        gbc.gridy = 2;
        counterPanel.add(operationHint, gbc);

        return counterPanel;
    }

    private void startCounterEditing() {
        if (isCounterEditing) return;

        isCounterEditing = true;
        CardLayout cl = (CardLayout) ((JPanel) counterField.getParent()).getLayout();
        cl.show((JPanel) counterField.getParent(), "edit");
        counterField.setText(String.valueOf(counter));
        counterField.selectAll();
        counterField.requestFocusInWindow();
    }

    private void endCounterEditing() {
        if (!isCounterEditing) return;

        try {
            String text = counterField.getText().trim();
            if (text.isEmpty()) {
                counter = 0;
            } else {
                int newValue = Integer.parseInt(text);
                counter = newValue;
            }
            updateDisplay();
            updateDifference();
            saveConfig();
            showTemporaryMessage("现占有库位已更新为: " + counter, new Color(33, 150, 243), 1500);
        } catch (NumberFormatException e) {
            showTemporaryMessage("请输入有效的数字", Color.RED, 1000);
        }

        isCounterEditing = false;
        CardLayout cl = (CardLayout) ((JPanel) counterField.getParent()).getLayout();
        cl.show((JPanel) counterField.getParent(), "display");

        // 重新获得窗口焦点以响应USB按钮
        requestFocusInWindow();
    }

    private void cancelCounterEditing() {
        isCounterEditing = false;
        CardLayout cl = (CardLayout) ((JPanel) counterField.getParent()).getLayout();
        cl.show((JPanel) counterField.getParent(), "display");
        requestFocusInWindow();
    }

    private JPanel createDifferencePanel() {
        differencePanel = new JPanel(new GridBagLayout());
        differencePanel.setBackground(Color.WHITE);
        differencePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));

        // 差值标题
        JLabel titleLabel = new JLabel("剩余库位");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(DIFFERENCE_COLOR);

        // 差值显示
        differenceLabel = new JLabel();
        differenceLabel.setFont(new Font("Arial", Font.BOLD, 48));
        differenceLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // 公式说明
        JLabel formulaHint = new JLabel("实时计算: 总库位 - 现占有库位");
        formulaHint.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        formulaHint.setForeground(new Color(150, 150, 150));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(5, 10, 5, 10);
        differencePanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 10, 10, 10);
        differencePanel.add(differenceLabel, gbc);

        gbc.gridy = 2;
        differencePanel.add(formulaHint, gbc);

        // 初始化差值显示
        updateDifference();

        return differencePanel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 15));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // 增加按钮
        incrementButton = createLargeButton("+ 增加", INCREMENT_COLOR);
        incrementButton.addActionListener(e -> increment());
        incrementButton.setToolTipText("USB大按钮1 - 增加计数");

        // 减少按钮
        decrementButton = createLargeButton("- 减少", DECREMENT_COLOR);
        decrementButton.addActionListener(e -> decrement());
        decrementButton.setToolTipText("USB大按钮2 - 减少计数");

        // 重置按钮
        resetButton = createLargeButton("↺ 重置计数", RESET_COLOR);
        resetButton.addActionListener(e -> resetCounter());

        // 配置按钮
        configButton = createLargeButton("⚙ 配置按键", CONFIG_COLOR);
        configButton.addActionListener(e -> showConfigDialog());

        panel.add(incrementButton);
        panel.add(decrementButton);
        panel.add(resetButton);
        panel.add(configButton);

        return panel;
    }

    private JButton createLargeButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));

        instructionLabel = new JLabel();
        updateInstructionLabel();
        instructionLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        instructionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusPanel.setBackground(new Color(245, 245, 245));

        JLabel statusLabel = new JLabel("√ 程序运行中 | 点击数字直接编辑 | 点击外部自动保存");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(100, 100, 100));
        statusPanel.add(statusLabel);

        panel.add(instructionLabel, BorderLayout.CENTER);
        panel.add(statusPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void setupGlobalFocusListener() {
        // 全局鼠标监听，点击其他区域时自动移除焦点
        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            @Override
            public void eventDispatched(AWTEvent event) {
                if (event instanceof MouseEvent) {
                    MouseEvent me = (MouseEvent) event;
                    if (me.getID() == MouseEvent.MOUSE_PRESSED) {
                        Component clickedComponent = me.getComponent();
                        // 如果总库位正在编辑，且点击的不是编辑框，则结束编辑
                        if (isValue1Editing && value1Field != null) {
                            if (clickedComponent != value1Field &&
                                    !SwingUtilities.isDescendingFrom(clickedComponent, value1Field)) {
                                endValue1Editing();
                            }
                        }
                        // 如果现占有库位正在编辑，且点击的不是编辑框，则结束编辑
                        if (isCounterEditing && counterField != null) {
                            if (clickedComponent != counterField &&
                                    !SwingUtilities.isDescendingFrom(clickedComponent, counterField)) {
                                endCounterEditing();
                            }
                        }
                    }
                }
            }
        }, AWTEvent.MOUSE_EVENT_MASK);
    }

    private void updateDifference() {
        int difference = value1 - counter;
        differenceLabel.setText(String.valueOf(difference));

        // 根据差值改变颜色
        if (difference > 0) {
            differenceLabel.setForeground(INCREMENT_COLOR);
        } else if (difference < 0) {
            differenceLabel.setForeground(DECREMENT_COLOR);
        } else {
            differenceLabel.setForeground(DIFFERENCE_COLOR);
        }
    }

    private void increment() {
        if (isCounterEditing) {
            endCounterEditing();
        }
        counter++;
        updateDisplay();
        playBeep();
        animateButton(incrementButton);
        updateDifference();
        saveConfig();
    }

    private void decrement() {
        if (isCounterEditing) {
            endCounterEditing();
        }
        counter--;
        updateDisplay();
        playBeep();
        animateButton(decrementButton);
        updateDifference();
        saveConfig();
    }

    private void animateButton(JButton button) {
        final Color originalColor = button.getBackground();
        button.setBackground(originalColor.brighter());
        Timer timer = new Timer(100, e -> button.setBackground(originalColor));
        timer.setRepeats(false);
        timer.start();
    }

    private void updateDisplay() {
        countLabel.setText(String.valueOf(counter));

        if (!isCounterEditing) {
            // 只有在非编辑状态才更新颜色
            if (counter > 0) {
                countLabel.setForeground(INCREMENT_COLOR);
            } else if (counter < 0) {
                countLabel.setForeground(DECREMENT_COLOR);
            } else {
                countLabel.setForeground(new Color(33, 150, 243));
            }
        }

        setTitle("USB大按钮计数器 - 现占有库位: " + counter + " | 差值: " + (value1 - counter));
    }


    private void updateInstructionLabel() {
        String incrementText = incrementKeyCode != 0 ?
                "增加键: " + incrementDeviceName + " (键值: " + incrementKeyCode + ")" :
                "增加键: 未配置";
        String decrementText = decrementKeyCode != 0 ?
                "减少键: " + decrementDeviceName + " (键值: " + decrementKeyCode + ")" :
                "减少键: 未配置";

        instructionLabel.setText(incrementText + "   |   " + decrementText);
    }

    private void saveAllValues() {
        saveConfig();
    }

    private void resetCounter() {
        if (isCounterEditing) {
            endCounterEditing();
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要将现占有库位的计数器重置为0吗？\n当前计数: " + counter,
                "确认重置",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            counter = 0;
            updateDisplay();
            updateDifference();
            saveConfig();
            showTemporaryMessage("计数器已重置为0", RESET_COLOR, 1500);
            playBeep();
        }
    }

    // 其他方法保持不变...
    private void setupKeyListener() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(new KeyEventDispatcher() {
                    @Override
                    public boolean dispatchKeyEvent(KeyEvent e) {
                        if (e.getID() == KeyEvent.KEY_PRESSED) {
                            handleKeyPress(e);
                        }
                        return false;
                    }
                });
        setFocusable(true);
        requestFocusInWindow();
    }

    private void handleKeyPress(KeyEvent e) {
        int keyCode = e.getKeyCode();

        // 如果正在编辑总库位或现占有库位，不处理USB按键
        if (isValue1Editing || isCounterEditing) {
            return;
        }

        if (isLearningMode) {
            handleLearningMode(keyCode);
            return;
        }

        if (keyCode != 0 && incrementKeyCode != 0 && keyCode == incrementKeyCode) {
            increment();
            showKeyFeedback("➕ 增加键被按下", INCREMENT_COLOR);
        } else if (keyCode != 0 && decrementKeyCode != 0 && keyCode == decrementKeyCode) {
            decrement();
            showKeyFeedback("➖ 减少键被按下", DECREMENT_COLOR);
        } else if (keyCode != 0) {
            String keyText = KeyEvent.getKeyText(keyCode);
            System.out.println("未配置的按键: " + keyText + " (键值: " + keyCode + ")");
            showTemporaryMessage("⚠️ 未配置的按键: " + keyText + " (键值: " + keyCode + ")",
                    Color.ORANGE, 1500);
        }
    }

    private void handleLearningMode(int keyCode) {
        String keyText = KeyEvent.getKeyText(keyCode);

        if (learningTarget.equals("increment")) {
            incrementKeyCode = keyCode;
            incrementDeviceName = keyText;
            saveConfig();
            updateInstructionLabel();
            showTemporaryMessage("✅ 增加键已设置为: " + keyText, INCREMENT_COLOR, 2000);
            isLearningMode = false;
            learningTarget = null;
        } else if (learningTarget.equals("decrement")) {
            decrementKeyCode = keyCode;
            decrementDeviceName = keyText;
            saveConfig();
            updateInstructionLabel();
            showTemporaryMessage("✅ 减少键已设置为: " + keyText, DECREMENT_COLOR, 2000);
            isLearningMode = false;
            learningTarget = null;
        }

        configButton.setEnabled(true);
        incrementButton.setEnabled(true);
        decrementButton.setEnabled(true);
        resetButton.setEnabled(true);
    }

    private void showKeyFeedback(String message, Color color) {
        Border originalBorder = counterPanel.getBorder();
        Border highlightBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 4),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        );
        counterPanel.setBorder(highlightBorder);

        Timer timer = new Timer(200, e -> {
            counterPanel.setBorder(originalBorder);
        });
        timer.setRepeats(false);
        timer.start();

        showTemporaryMessage(message, color, 500);
    }

    private void showConfigDialog() {
        String[] options = {"设置增加键", "设置减少键", "查看当前配置", "清除配置"};
        int choice = JOptionPane.showOptionDialog(this,
                "请选择要配置的USB大按钮：\n\n" +
                        "1. 按下对应的USB按钮进行设置\n" +
                        "2. 程序会自动识别按键代码\n\n" +
                        "当前配置：\n" +
                        "增加键: " + (incrementKeyCode != 0 ? incrementDeviceName + " (代码:" + incrementKeyCode + ")" : "未设置") + "\n" +
                        "减少键: " + (decrementKeyCode != 0 ? decrementDeviceName + " (代码:" + decrementKeyCode + ")" : "未设置"),
                "USB大按钮配置",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        switch (choice) {
            case 0:
                startLearningMode("increment");
                break;
            case 1:
                startLearningMode("decrement");
                break;
            case 2:
                showCurrentConfig();
                break;
            case 3:
                clearConfig();
                break;
        }
    }

    private void startLearningMode(String target) {
        isLearningMode = true;
        learningTarget = target;

        configButton.setEnabled(false);
        incrementButton.setEnabled(false);
        decrementButton.setEnabled(false);
        resetButton.setEnabled(false);

        String message = target.equals("increment") ?
                "请按下要设置为【增加】的USB按钮..." :
                "请按下要设置为【减少】的USB按钮...";

        JOptionPane.showMessageDialog(this,
                message + "\n\n程序将自动识别按键代码。\n点击确定后，在5秒内按下USB按钮。",
                "学习模式",
                JOptionPane.INFORMATION_MESSAGE);

        Timer timer = new Timer(5000, e -> {
            if (isLearningMode) {
                isLearningMode = false;
                learningTarget = null;
                configButton.setEnabled(true);
                incrementButton.setEnabled(true);
                decrementButton.setEnabled(true);
                resetButton.setEnabled(true);
                showTemporaryMessage("⏰ 学习超时，请重试", Color.RED, 2000);
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void showCurrentConfig() {
        String config = "当前配置：\n\n" +
                "增加键:\n" +
                "  设备名称: " + incrementDeviceName + "\n" +
                "  按键代码: " + (incrementKeyCode != 0 ? incrementKeyCode : "未设置") + "\n\n" +
                "减少键:\n" +
                "  设备名称: " + decrementDeviceName + "\n" +
                "  按键代码: " + (decrementKeyCode != 0 ? decrementKeyCode : "未设置") + "\n\n" +
                "数值配置：\n" +
                "  总库位: " + value1 + "\n" +
                "  现占有库位: " + counter + "\n" +
                "  剩余库位: " + (value1 - counter);

        JOptionPane.showMessageDialog(this, config, "当前配置", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearConfig() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要清除所有按键配置吗？\n总库位和现占有库位的数值将保留。",
                "确认清除",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            incrementKeyCode = 0;
            decrementKeyCode = 0;
            incrementDeviceName = "未设置";
            decrementDeviceName = "未设置";
            saveConfig();
            updateInstructionLabel();
            showTemporaryMessage("✅ 所有按键配置已清除", Color.GRAY, 2000);
        }
    }

    private void showTemporaryMessage(String message, Color color, int duration) {
        final JLabel tempLabel = new JLabel(message);
        tempLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        tempLabel.setForeground(color);
        tempLabel.setHorizontalAlignment(SwingConstants.CENTER);
        tempLabel.setOpaque(true);
        tempLabel.setBackground(new Color(255, 255, 200));
        tempLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        getContentPane().add(tempLabel, BorderLayout.NORTH);
        getContentPane().revalidate();

        Timer timer = new Timer(duration, e -> {
            getContentPane().remove(tempLabel);
            getContentPane().revalidate();
            getContentPane().repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void playBeep() {
        Toolkit.getDefaultToolkit().beep();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Button.font", new Font("微软雅黑", Font.PLAIN, 12));
            UIManager.put("Label.font", new Font("微软雅黑", Font.PLAIN, 12));
            UIManager.put("OptionPane.font", new Font("微软雅黑", Font.PLAIN, 12));
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            USBCounterPro app = new USBCounterPro();
            app.setVisible(true);

            if (app.incrementKeyCode == 0 && app.decrementKeyCode == 0) {
                JOptionPane.showMessageDialog(app,
                        "🎉 欢迎使用USB大按钮计数器！\n\n" +
                                "功能说明：\n" +
                                "• 总库位: 可编辑的基准值（点击数字直接编辑）\n" +
                                "• 现占有库位: 可编辑的计数值（点击数字直接编辑）\n" +
                                "• 剩余库位: 实时显示差值（总库位 - 现占有库位）\n\n" +
                                "编辑方式：\n" +
                                "• 点击数字进入编辑模式\n" +
                                "• 输入数字后按Enter确认\n" +
                                "• 按ESC取消编辑\n" +
                                "• 点击其他区域自动保存\n\n" +
                                "所有数据会自动保存，下次启动自动恢复。",
                        "使用说明",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }
}