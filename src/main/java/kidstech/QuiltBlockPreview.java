package kidstech;

import java.awt.image.BufferedImage;
import java.util.List;

import javax.swing.SwingUtilities;

import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import kidstech.pngGeneration.DQGeneratePNG;
import kidstech.quiltObjects.Block;
import kidstech.quiltObjects.Fabric;
import kidstech.quiltObjects.Patch;
import kidstech.quiltObjects.Tile;


// Preview Quilt Block Save Window
public class QuiltBlockPreview {

    private final DQImagePanelAbstract dqip;
    private final Stage saveWindow;
    private Block tempBlock; 
    private ImageView quiltBlockPreview;

    public QuiltBlockPreview(DQImagePanelAbstract dqip) {
        this.dqip = dqip;
        this.saveWindow = new Stage();
        this.saveWindow.setTitle("Save Quilt Block");
    }

    public void display() {
        String tempBlockName = "tempBlockName";
        this.tempBlock = dqip.translateQuiltBlock(tempBlockName);
        int selectedQuiltSize = dqip.getQuiltSize();


        if (this.tempBlock == null) {
          System.err.println("Quilt block could not be generated");
          return;
        } 

        // generate DigiQuilt Preview Quilt Block
        BufferedImage previewBufferedImg = DQGeneratePNG.generateQuiltPNG(tempBlock, selectedQuiltSize);

        if (previewBufferedImg == null) {
            System.err.println("Preview could not be generated");
            return;
        }

        Image quiltBlock = SwingFXUtils.toFXImage(previewBufferedImg, null);
        this.quiltBlockPreview = new ImageView(quiltBlock);

        this.quiltBlockPreview.setFitHeight(500);
        this.quiltBlockPreview.setFitWidth(500);

        // generate QuiltGrab
        BufferedImage quiltGrabBufferedImage = DQGeneratePNG.generateGrabPNG(dqip);

        if (quiltGrabBufferedImage == null) {
            System.err.println("Quilt Grab could not be generated");
            return;
        }

        Image quiltGrab = SwingFXUtils.toFXImage(quiltGrabBufferedImage, null);
        ImageView quiltGrabImageView = new ImageView(quiltGrab);

        // logic from ImageResize but for ImageView
        quiltGrabImageView.setFitHeight(500);
        quiltGrabImageView.setFitWidth((quiltGrab.getWidth() * 500) / quiltGrab.getHeight());

        Pane previewPane = new Pane(this.quiltBlockPreview);
        Circle previewCursor = createCursor();
        previewPane.getChildren().add(previewCursor);

        Pane quiltGrabPane = new Pane(quiltGrabImageView);
        Circle quiltGrabCursor = createCursor();
        quiltGrabPane.getChildren().add(quiltGrabCursor);

        quiltGrabPane.addEventHandler(MouseEvent.MOUSE_MOVED, e -> updateCursors(e, quiltGrabCursor, previewCursor));
        quiltGrabPane.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> updateCursors(e, quiltGrabCursor, previewCursor));

        previewPane.addEventHandler(MouseEvent.MOUSE_MOVED, e -> updateCursors(e, previewCursor, quiltGrabCursor));
        previewPane.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> updateCursors(e, previewCursor, quiltGrabCursor));

        quiltGrabPane.setOnMouseEntered(e -> { quiltGrabCursor.setVisible(true); previewCursor.setVisible(true); });
        previewPane.setOnMouseEntered(e -> { quiltGrabCursor.setVisible(true); previewCursor.setVisible(true); });

        quiltGrabPane.setOnMouseClicked((MouseEvent click) -> {
            clickTriangle(click, quiltGrabPane);
        });

        previewPane.setOnMouseClicked((MouseEvent click) -> {
            clickTriangle(click, previewPane);
        });

        Label blockNameLabel = new Label("Block Name:");
        TextField quiltBlockName = new TextField();

        quiltBlockName.setPromptText("Block Name...");

        // set up exit and save buttons
        Button confirmSave = new Button("Save");
        Button exit = new Button("Exit");

        confirmSave.setOnAction(new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                String confirmedBlockName = quiltBlockName.getText();

                if (!confirmedBlockName.isEmpty()) {
                    dqip.saveQuiltBlock(confirmedBlockName, QuiltBlockPreview.this.tempBlock);
                    saveWindow.close();
                }
            }
        });

        exit.setOnAction(new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                saveWindow.close();
                System.out.println("Exiting Save Window...");
            }
        });

        HBox saveSelectOptions = new HBox(8, exit, confirmSave);
        saveSelectOptions.setAlignment(Pos.CENTER);

        // set up save options
        
        // HBox quiltBlockImages = new HBox(quiltGrabImageView, quiltBlockPreview);
        HBox quiltBlockImages = new HBox(quiltGrabPane, previewPane);
        quiltBlockImages.setAlignment(Pos.CENTER);

        Label instr1 = new Label("Click any triangles that aren't the same color in both versions of your quilt.");
        instr1.setFont(new Font("Arial", 18));

        Label instr2 = new Label("Left click for next closest color and right click for previous closest color.");
        instr2.setFont(new Font("Arial", 18)); 

        VBox instructions = new VBox(10, instr1, instr2);
        instructions.setAlignment(Pos.CENTER);

        VBox saveOptions = new VBox(10, instructions, quiltBlockImages, blockNameLabel, quiltBlockName, saveSelectOptions);
        saveOptions.setAlignment(Pos.CENTER);
        saveOptions.setPadding(new Insets(20));

        Scene saveScene = new Scene(saveOptions);
        saveWindow.setScene(saveScene);
        saveWindow.show();
    }

    private Circle createCursor() {
        Circle circle = new Circle(5);
        circle.setVisible(false);
        circle.setMouseTransparent(true);
        return circle;
    }

    private void updateCursors(MouseEvent e, Circle activeCursor, Circle mirroredCursor) {
        activeCursor.setCenterX(e.getX());
        activeCursor.setCenterY(e.getY());

        mirroredCursor.setCenterX(e.getX());
        mirroredCursor.setCenterY(e.getY());
    }

    private void clickTriangle (MouseEvent e, Pane pane) {
        double clickedX = e.getX();
        double clickedY = e.getY();
            
        System.out.println("Clicked: " + "X= " + (clickedX - 1) + ", Y=" + (clickedY - 1));

        double patchSize = (500/dqip.getQuiltSize());
        double squareSize = (patchSize / 2);

        int patchX = (int) (clickedX/patchSize);
        int patchY = (int) (clickedY/patchSize);

        int squareX = (int) ((clickedX - (patchX * patchSize)) / squareSize);
        int squareY = (int) ((clickedY - (patchY * patchSize)) / squareSize);

        System.out.println("Patch Coords: " + "X:" + (patchX) + " Y:" + (patchY));
        System.out.println("Square within Patch Coords: " + "X:" + (squareX) + " Y:" + (squareY));

        double squareStartX = ((patchX) * patchSize) + ((squareX) * squareSize);
        double squareStartY = ((patchY) * patchSize) + ((squareY) * squareSize);

        double triX = clickedX - (squareStartX + squareSize / 2);
        double triY = clickedY - (squareStartY + squareSize / 2);

        String triangleOrientation;
        int baseTriangle;
        int triangleNumber;
        String triangleName;

        if ((-triX >= triY) && (triX >= triY)  ) {
            triangleOrientation = "Top";
            baseTriangle = 1;
        } else if ((-triX >= triY)  && (triX <= triY)) {
            triangleOrientation = "Left";
            baseTriangle = 2;
        } else if ((-triX <= triY) && (triX >= triY)) {
            triangleOrientation = "Right";
            baseTriangle = 3;
        } else {
            triangleOrientation = "Bottom";
            baseTriangle = 4;
        }

        triangleNumber = (squareY * 8) + (squareX * 4) + baseTriangle;
        triangleName = "Triangle" + triangleNumber;

        System.out.println("Triangle Orientation: " + triangleOrientation);
        System.out.println("Triangle Number: " + triangleName);

        String triangleKey = patchX + "," + patchY + "," + triangleNumber;

        List<String> rankedColors = dqip.getTriangleColorRankings().get(triangleKey);

        int sideSize = this.tempBlock.getSideSize();
        Patch currentPatch = this.tempBlock.getPatch((patchY * sideSize) + patchX);
        String currentColor = currentPatch.getTile(triangleNumber - 1).name();

        int currentIndex = rankedColors.indexOf(currentColor);
        String nextColor = rankedColors.get((currentIndex + 1) % rankedColors.size());
        String previousColor = rankedColors.get(((currentIndex-1) + rankedColors.size()) % rankedColors.size());

        if (e.getButton() == MouseButton.PRIMARY) {
            updateTriangle(this.tempBlock, patchX, patchY, triangleNumber, Fabric.valueOf(nextColor));
        } else if (e.getButton() == MouseButton.SECONDARY) {
            System.out.println("Right click");
            updateTriangle(this.tempBlock, patchX, patchY, triangleNumber, Fabric.valueOf(previousColor));
        }

        BufferedImage updatedImg = DQGeneratePNG.generateQuiltPNG(this.tempBlock, dqip.getQuiltSize());
        if (updatedImg != null) {
            this.quiltBlockPreview.setImage(SwingFXUtils.toFXImage(updatedImg, null));
        }        
    }

    public void updateTriangle(Block block, int over, int down, int triangleNumber, Fabric fabric) {
        int sideSize = block.getSideSize();
        int patchLocation = (down * sideSize) + over;

        Patch targetPatch = block.getPatch(patchLocation);
        int tileIndex = triangleNumber - 1;
        
        targetPatch.setTile(tileIndex, fabric);
    }
}