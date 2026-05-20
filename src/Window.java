import java.io.File;
import java.io.IOException;

import javax.swing.JOptionPane;
import javax.swing.filechooser.FileSystemView;

public class Window
{
	//TODO paths
	static File mainFolder = new File(((FileSystemView.getFileSystemView().getHomeDirectory()).toString())+"\\BCount");
	static File countSheet = new File((mainFolder.toString())+"\\Daily Count Sheet.txt");
	static File settingsFile = new File((mainFolder.toString())+"\\Settings.txt");			
	static File hourCountSheet = new File((mainFolder.toString())+"\\Hour Count.txt");
	static File backUpHour = new File((mainFolder.toString())+"\\back up hours.txt");
	static File backUpCounts = new File((mainFolder.toString())+"\\back up counts.txt");
	
	Window()
	{
		
			try {
				Runtime.getRuntime().exec("attrib +H "+Window.mainFolder.getAbsolutePath());
			} catch (IOException ioio) {}

	try{
		int check = 0;
			if(Window.mainFolder.exists() && Window.mainFolder.isDirectory())
			{
				++check;
			}else{
				boolean o0 = Window.mainFolder.mkdir();
				if(!o0)
				{
					JOptionPane.showMessageDialog(null,"Trouble in creating main folder on the file path.", "BCount -ERRROR", JOptionPane.WARNING_MESSAGE);
				}else{
					++check;
				}
			}

			if(Window.settingsFile.exists())
			{
				++check;
			}else{
				boolean o3 = Window.settingsFile.createNewFile();
				if(!o3)
				{
					JOptionPane.showMessageDialog(null,"Trouble in creating settings file on the file path.", "BCount -ERRROR", JOptionPane.WARNING_MESSAGE);
				}else{
					++check;
				}
			}
			
			if(Window.countSheet.exists())
			{
				++check;
			}else{
				boolean o2 = Window.countSheet.createNewFile();
				if(!o2)
				{
					JOptionPane.showMessageDialog(null,"Trouble in creating counts file on the file path.", "BCount -ERRROR", JOptionPane.WARNING_MESSAGE);
				}else{
					++check;
				}
			}
			
			if(Window.hourCountSheet.exists())
			{
				++check;
			}else{
				boolean o2 = Window.hourCountSheet.createNewFile();
				if(!o2)
				{
					JOptionPane.showMessageDialog(null,"Trouble in creating hour sheet on the file path.", "BCount -ERRROR", JOptionPane.WARNING_MESSAGE);
				}else{
					++check;
				}
			}
			
			
			if(Window.backUpCounts.exists())
			{
				++check;
			}else{
				boolean o2 = Window.backUpCounts.createNewFile();
				if(!o2)
				{
					JOptionPane.showMessageDialog(null,"Trouble in creating counts back-up on the file path.", "BCount -ERRROR", JOptionPane.WARNING_MESSAGE);
				}else{
					++check;
				}
			}
			
			if(Window.backUpHour.exists())
			{
				++check;
			}else{
				boolean o2 = Window.backUpHour.createNewFile();
				if(!o2)
				{
					JOptionPane.showMessageDialog(null,"Trouble in creating hours back-up on the file path.", "BCount -ERRROR", JOptionPane.WARNING_MESSAGE);
				}else{
					++check;
				}
			}
			
			if(check>=5)
			{
				new Tracker();
			}
			
		}catch(Exception i) {}
	}
	
}
