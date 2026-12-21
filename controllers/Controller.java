package controllers;

import models.Explorer_Files;
import models.FileNode;
import models.Folder;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import Func.Handle_Keyboard;
import Func.MessageStyle;
import Func.OutputPanel;
import application.FXapplication;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import services.AnalyzerFacade;

public class Controller {

	@FXML private MenuItem load_file_menu ;
    @FXML private Button load_file_button ;
    @FXML private Button analysis_button ;
    @FXML private Button multi_analysis_button ;


    @FXML private TextArea text_display ;


    @FXML private TabPane main_TabPane ;
    @FXML private Tab console_tab ;
    @FXML private Tab problem_tab ;
    @FXML private Tab terminal_tab ;
    @FXML private Tab details_tab ;

    @FXML private TextArea details_tab_textarea ;
    @FXML private TextArea console_tab_textarea ;
    @FXML private TextArea problem_tab_textarea ;

    @FXML private MenuItem  screen_btn ;
    @FXML private MenuItem close_folder_menuitem ;
    @FXML private RadioMenuItem multi_analysis ;


    @FXML private TabPane main_tab ;
    @FXML private Tab content_tab ;
    @FXML private Tab Multi_analysis_tab ;


    @FXML private TextArea display_list_content ;
    @FXML private ListView<String> list_view ;
    @FXML private ProgressBar progress_bar  ;


    @FXML private TreeView<String> main_TreeView  ;



           // top-level folders shown in the tree
           private ArrayList <Folder> main_folder = new ArrayList<>() ;
           private TreeItem <String> main_folder_root = new TreeItem<>("ROOT") ;

           // the node (file OR folder) currently selected, null if none
           private FileNode selected = null ;

           private int total_selectedItems = 0 ;

           private ArrayList<Explorer_Files> Files = null ;

           // Facade pattern: the controller talks to this one class
           // (it hides the creators, FileLoader, the analysis commands and FileDetails).
           private final AnalyzerFacade facade = new AnalyzerFacade() ;

           // Strategy pattern: the contexts that hold a MessageStyle (created in initialize)
           private OutputPanel problemPanel ;
           private OutputPanel detailsPanel ;



			/* ---------------------------- helpers ---------------------------- */

			/** Shows an error message in the "problem" tab. */
			private void showError ( String message ) {

				main_TabPane.getSelectionModel().select( problem_tab ) ;
				problemPanel.show( MessageStyle.ERROR , message ) ;
			}

			/** Shows a warning (a user mistake, not a failure) in the same "problem" tab:
			 *  same context (problemPanel), different strategy, swapped at runtime. */
			private void showWarning ( String message ) {

				main_TabPane.getSelectionModel().select( problem_tab ) ;
				problemPanel.show( MessageStyle.WARNING , message ) ;
			}

			/** Shows text in the "details" tab. */
			private void showDetails ( String text ) {

				main_TabPane.getSelectionModel().select( details_tab ) ;
				detailsPanel.show( MessageStyle.NORMAL , text ) ;
			}

			/** Finds the model node (file or folder) that owns a tree item, or null. */
			private FileNode findNode ( TreeItem<?> item ) {

				for ( Folder f : main_folder ) {
					FileNode node = f.findByTreeItem( item ) ;
					if ( node != null ) return node ;
				}
				return null ;
			}

			/** The top-level folder that contains (or is) the given node. */
			private Folder findRootFolder ( FileNode node ) {

				for ( Folder f : main_folder )
					if ( f.findByTreeItem( node.getTreeItem() ) != null )
						return f ;

				return null ;
			}

			/** Returns the "default" folder, creating it (in first position) when missing. */
			private Folder getOrCreateDefaultFolder () {

				if ( ! main_folder.isEmpty() && main_folder.get(0).getName().equals( Folder.DEFAULT_NAME ) )
					return main_folder.get(0) ;

				Folder folder = facade.createDefaultFolder() ;     // Facade -> Factory Method
				main_folder.add( 0 , folder ) ;
				return folder ;
			}


			public  void ConnectItem (  TreeItem<String>  item ) {

				main_folder_root.getChildren().add(item) ;
				main_folder_root.setExpanded(true);

				main_TreeView.setShowRoot(false);
				main_TreeView.setRoot( main_folder_root );

			}


			public void RemoveFromTree ( Folder folder ) {

				// removes the folder and, with it, everything below it
				main_folder_root.getChildren().remove( folder.getTreeItem() );
			}


			public void ClearDisplay () {

				problem_tab_textarea.clear();
				console_tab_textarea.clear();
				details_tab_textarea.clear();
				text_display.clear();
				progress_bar.progressProperty().unbind();

				progress_bar.setProgress(0);

			}

			/** Redraws the console tab for the selected file (used after undo / redo). */
			private void refreshConsole () {

				console_tab_textarea.clear() ;

				if ( selected != null && ! selected.isFolder() ) {

					Explorer_Files file = (Explorer_Files) selected ;

					if ( ! file.isStatistics_Empty() )
						console_tab_textarea.setText( file.getStatisitcs() ) ;
				}

				main_TabPane.getSelectionModel().select( console_tab ) ;

				DisplayItem_Result() ;     // the multi-analysis panel shows the new state too
			}


    @FXML
    private void LoadFile() {

        FileChooser filechooser = new FileChooser();
        filechooser.setTitle("please choose a file");
        File file = filechooser.showOpenDialog(null);
        if (file == null) return;

        if (!Explorer_Files.isFileAllowed(file)) {
            showWarning( "Cant Load This Type of file\nLoad only " + Explorer_Files.getFilesTypes() );
            return;
        }

        Folder target = getOrCreateDefaultFolder();

        for (Explorer_Files existing : target.collectFiles()) {
            if (file.getAbsolutePath().equals(existing.getFile().getAbsolutePath())) {
                selected = null;
                showWarning( " This file already exists , please choose another one " );
                return;
            }
        }

        progress_bar.progressProperty().unbind();
        progress_bar.setProgress(0);

        Task<Explorer_Files> loadTask = new Task<>() {
            @Override
            protected Explorer_Files call() throws Exception {
                // Facade: creation (Factory) + reading, in one call
                return facade.loadFile( file , p -> updateProgress( p , 1 ) );
            }
        };

        progress_bar.progressProperty().bind(loadTask.progressProperty());

        loadTask.setOnSucceeded(e -> {
            Explorer_Files document = loadTask.getValue();

            target.add(document);          // adds it to the folder AND to the tree
            selected = document;

            text_display.setText(document.getConent());

            target.getTreeItem().setExpanded(true);

            if (!target.isConnected()) {
                target.Connected();
                ConnectItem(target.getTreeItem());
            }

            showDetails( facade.details(file) );

            problem_tab_textarea.clear();
            progress_bar.progressProperty().unbind();
            progress_bar.setProgress(1);
        });

        loadTask.setOnFailed(e -> {
            progress_bar.progressProperty().unbind();
            progress_bar.setProgress(0);
            showError( "Error occurred during file loading" );
        });

        new Thread(loadTask).start();

        selected = null;
    }




@FXML
private void LoadFolder() throws IOException {

    DirectoryChooser directoryChooser = new DirectoryChooser();
    directoryChooser.setTitle("Select a folder");
    File folder_selected = directoryChooser.showDialog(null);
    if (folder_selected == null) {
        selected = null;
        return;
    }

    for (Folder f : main_folder) {
        if (f.getAbsPath().equals(folder_selected.getAbsolutePath())) {
            showWarning( "This folder is already loaded, please choose another one" );
            return;
        }
    }

    progress_bar.progressProperty().unbind();
    progress_bar.setProgress(0);

    Task<Folder> loadFolderTask = new Task<>() {

        @Override
        protected Folder call() throws Exception {
            // Facade: recursive creation (Factory + Composite) + reading, in one call
            return facade.loadFolder( folder_selected , p -> updateProgress( p , 1 ) );
        }
    };

    progress_bar.progressProperty().bind(loadFolderTask.progressProperty());

    loadFolderTask.setOnSucceeded(e -> {

        Folder folder = loadFolderTask.getValue();
        if (!folder.isConnected()) {
            folder.Connected();
            ConnectItem(folder.getTreeItem());
        }

        main_folder.add(folder);
        main_TreeView.getSelectionModel().select(folder.getTreeItem());

        selected = null;

        progress_bar.progressProperty().unbind();
        progress_bar.setProgress(1);
        problem_tab_textarea.clear();
    });

    loadFolderTask.setOnFailed(e -> {
        progress_bar.progressProperty().unbind();
        progress_bar.setProgress(0);
        showError( "Error occurred during folder loading" );
    });

    new Thread(loadFolderTask).start() ;
}



@FXML
public void CloseFolder() {

    Folder folder = (selected == null) ? null : findRootFolder(selected);

    if (folder == null) {
        showWarning( " please choose a folder first " );
        return;
    }

    // quick and touches the live tree + main_folder, so it stays on the FX thread
    main_folder.remove(folder);
    RemoveFromTree(folder);
    facade.clearHistory();               // undo must never act on files that are gone

    selected = null;
    ClearDisplay();
    progress_bar.setProgress(1);
}


/** Composite: removes the selected file (or sub-folder) from its parent folder only. */
@FXML
public void RemoveFile() {

    if (selected == null) {
        showWarning( " please choose a file first " );
        return;
    }

    if (selected instanceof Folder && main_folder.contains(selected)) {
        CloseFolder();                   // a top-level folder: same as closing it
        return;
    }

    for (Folder root : main_folder) {

        Folder parent = root.findParentOf(selected);

        if (parent != null) {
            parent.remove(selected);     // removes the node AND its tree item
            facade.clearHistory();
            selected = null;
            ClearDisplay();
            return;
        }
    }

    showError( "Could not find the selected item in the tree" );
}


@FXML
private void SelectFile() throws IOException {

    TreeItem<String> selectedItem = main_TreeView.getSelectionModel().getSelectedItem();

    selected = null;

    if (selectedItem == null) return;

    selected = findNode(selectedItem);

    ClearDisplay();

    if (selected != null && !selected.isFolder()) {

        Explorer_Files document = (Explorer_Files) selected;

        if (multi_analysis.isSelected()) {
            ObservableList<TreeItem<String>> selectedItems = main_TreeView.getSelectionModel().getSelectedItems();
            total_selectedItems = selectedItems.size();

            showDetails( " Items selected " + total_selectedItems );
        } else {
            // the content was already loaded by the facade: no need to read the disk again
            text_display.setText(document.getConent());
            showDetails( facade.details( document.getFile() ) );
        }

        progress_bar.setProgress(1);
    }
}





@FXML
private void AnalysisFile() {

    if (selected == null || selected.isFolder()) {
        showWarning( "Select a file before analysis" );
        return;
    }

    Explorer_Files file = (Explorer_Files) selected;

    Task<Void> analysisTask = new Task<>() {
        @Override
        protected Void call() {
            updateProgress(0, 1);
            facade.analyze(file);          // Facade -> Command: runs every analysis (skipped if already done)
            updateProgress(1, 1);
            return null;
        }
    };

    progress_bar.progressProperty().unbind();
    progress_bar.progressProperty().bind(analysisTask.progressProperty());

    analysisTask.setOnSucceeded(e -> {
        console_tab_textarea.setText(file.getStatisitcs());
        main_TabPane.getSelectionModel().select(console_tab);
        progress_bar.progressProperty().unbind();
        progress_bar.setProgress(1);
    });

    analysisTask.setOnFailed(e -> {
        progress_bar.progressProperty().unbind();
        progress_bar.setProgress(0);
        showError( "Error occurred during analysis" );
    });

    new Thread(analysisTask).start();
}


@FXML
public void MultiSelc() {

	main_TreeView.getSelectionModel().clearSelection();
    var selectionModel = main_TreeView.getSelectionModel();


    if (multi_analysis.isSelected())
        selectionModel.setSelectionMode(SelectionMode.MULTIPLE);

   else {

          selectionModel.clearSelection();
          selectionModel.setSelectionMode(SelectionMode.SINGLE);
          total_selectedItems = 0 ;

        }
}

@FXML
public void Multi_analysis() {

    ClearDisplay();
    progress_bar.progressProperty().unbind();
    Files = null ;
    list_view.getItems().clear();

    if (multi_analysis.isSelected() && !main_TreeView.getSelectionModel().getSelectedItems().isEmpty()) {

        ObservableList<TreeItem<String>> selectedItems =
                main_TreeView.getSelectionModel().getSelectedItems();

        // a file selected together with its folder is only counted once
        Set<Explorer_Files> unique = new LinkedHashSet<>();

        for (TreeItem<String> item : selectedItems ) {

            FileNode node = findNode(item);

            if (node != null)
                unique.addAll(node.collectFiles());     // works the same for a file or a folder
        }

        main_tab.getSelectionModel().select(Multi_analysis_tab);

        Files = new ArrayList<>(unique);

        for ( Explorer_Files f : Files )
            list_view.getItems().add( f.getName() ) ;       // already on the FX thread

        final List<Explorer_Files> batch = List.copyOf(Files);

        Task<Void> multiTask = new Task<>() {
            @Override
            protected Void call() {
                facade.analyzeAll(batch);      // Facade -> Command: the whole batch = ONE undo step
                return null;
            }
        };

        progress_bar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);

        multiTask.setOnSucceeded(e -> {
            progress_bar.setProgress(1);
            DisplayItem_Result();              // refresh the item already selected in the list, if any
        });

        multiTask.setOnFailed(e -> {
            progress_bar.setProgress(0);
            showError( "Error occurred during multi-analysis" );
        });

        new Thread(multiTask).start();


    } else {

        showWarning( " activate Multi-analysis option first or select Files before that " );
        total_selectedItems = 0;
    }
}




  @FXML
  public void DisplayItem_Result () {

	  int index = list_view.getSelectionModel().getSelectedIndex()  ;

	  if ( Files == null || index < 0 || index >= Files.size() ) return ;

	  Explorer_Files file = Files.get(index) ;

	  display_list_content.setText(

			  " ===================File Statistic ========================= \n"+
			  ( file.isStatistics_Empty() ? "analysis not finished yet" : file.getStatisitcs() ) +

			   "\n"+
			   " ===================File Details ========================= \n"+

			   facade.details( file.getFile() ) );

  }


    /** Command pattern: undo the last analysis. */
    @FXML
    public void Undo () {

    	if ( ! facade.canUndo() ) {
    		showWarning( "Nothing to undo" ) ;
    		return ;
    	}

    	facade.undo() ;
    	refreshConsole() ;
    }

    /** Command pattern: redo the last undone analysis. */
    @FXML
    public void Redo () {

    	if ( ! facade.canRedo() ) {
    		showWarning( "Nothing to redo" ) ;
    		return ;
    	}

    	facade.redo() ;
    	refreshConsole() ;
    }

    @FXML
    public void ScreenAdjust () {

    	FXapplication.stage.setFullScreenExitHint("");
    	FXapplication.stage.setFullScreen(true);
    }



    @FXML
    public void initialize () {

        problemPanel = new OutputPanel( problem_tab_textarea ) ;
        detailsPanel = new OutputPanel( details_tab_textarea ) ;

        Platform.runLater(() -> {
            Handle_Keyboard.KeyEvents(FXapplication.scene, load_file_button, null);
            Handle_Keyboard.KeyEvents(FXapplication.scene, analysis_button, null);
            Handle_Keyboard.KeyEvents(FXapplication.scene, null, screen_btn);
        });

    }


}
