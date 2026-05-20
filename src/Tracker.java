import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import javax.swing.border.BevelBorder;
import javax.swing.border.Border;


public class Tracker extends JFrame implements ActionListener{

	private static final long serialVersionUID = 8168611185308480410L;
	
	//TODO main stuff
	int beginHour;
	int hourC = 0;
	JLabel cTxt = new JLabel("0");
	int total = 0;
	JPanel butGrp = new JPanel(new FlowLayout(FlowLayout.LEFT,1,1));
	JLabel tot = new JLabel("TOTAL: "+0);
	JButton nH;
	JButton cmin;
	JButton cplus;
	
	static ImageIcon logo = new ImageIcon(ClassLoader.getSystemResource("logo.png"));
	static ImageIcon sheetLogo = new ImageIcon(ClassLoader.getSystemResource("sheetLogo.png"));
	static ImageIcon setIcon = new ImageIcon(ClassLoader.getSystemResource("setIcon.png"));

	//	SETTINGS FILE: beginHour
	RandomAccessFile settingsR;
	RandomAccessFile raf;
	RandomAccessFile hourR;
	RandomAccessFile cb;
	RandomAccessFile ch;
	
	List<Integer> countList;
	List<String> hourList;
	
	JMenuBar menu = new JMenuBar();
	HourCountSheet countsheet = new HourCountSheet();
	
	Timer cpT = new Timer(10,this);
	int cpInt = 0;
	Timer cmT = new Timer(10,this);
	int cmInt = 0;
	Timer nhT = new Timer(10,this);
	int nhInt = 0;
	
	Tracker()
	{
		menuItems();
		
		cTxt.setPreferredSize(new Dimension(330,130));
		cTxt.setFont(new Font("Dialog",Font.BOLD,60));
		cTxt.setBackground(Color.white);
		cTxt.setOpaque(true);
		cTxt.setHorizontalAlignment(JLabel.CENTER);
		this.add(cTxt);
		
		butGrp.setPreferredSize(new Dimension(330,160));
		
		cplus = new JButton("COUNT+");
		cplus.setPreferredSize(new Dimension(164,78));
		cplus.addActionListener(this);
		cplus.setBackground(Color.white);
		cplus.setFocusPainted(false);
		cplus.addMouseListener(new MouseAdapter(){
			public void mouseEntered(MouseEvent me)
			{
				cplus.setBackground(new Color(125,222,250));
			}
			public void mouseExited(MouseEvent me)
			{
				cplus.setBackground(Color.white);
			}
			public void mousePressed(MouseEvent me)
			{
				cpT.start();
			}
		});
		
		cmin = new JButton("COUNT-");
		cmin.setPreferredSize(new Dimension(164,78));
		cmin.addActionListener(this);
		cmin.setBackground(Color.white);
		cmin.setFocusPainted(false);
		cmin.addMouseListener(new MouseAdapter(){
			public void mouseEntered(MouseEvent me)
			{
				cmin.setBackground(new Color(125,222,250));
			}
			public void mouseExited(MouseEvent me)
			{
				cmin.setBackground(Color.white);
			}
			public void mousePressed(MouseEvent me)
			{
				cmT.start();
			}
		});
		

		
		nH = new JButton("New Hour");
		nH.setPreferredSize(new Dimension(328,78));
		nH.addActionListener(this);		
		nH.setBackground(Color.white);
		nH.setFocusPainted(false);
		nH.addMouseListener(new MouseAdapter(){
			public void mouseEntered(MouseEvent me)
			{
				nH.setBackground(new Color(125,250,162));
			}
			public void mouseExited(MouseEvent me)
			{
				nH.setBackground(Color.white);
			}
			public void mousePressed(MouseEvent me)
			{
				nhT.start();
			}
		});
		

		
		butGrp.add(cplus);
		butGrp.add(cmin);
		butGrp.add(nH);
		
		tot.setFont(new Font("SansSerif",Font.PLAIN,17));

		this.read();
		this.add(butGrp);
		this.add(tot);
		this.setIconImage(logo.getImage());
		this.setTitle("BCountUp");
		this.setLayout(new FlowLayout(FlowLayout.CENTER));
		this.setResizable(false);
		this.setJMenuBar(menu);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setSize(350,420);
		this.setVisible(true);
	}
	
	
	//TODO menu
	JMenuItem reset;
	JMenuItem cSheet;
	JMenu set;
	JMenuItem cBh;
	JMenuItem defRes;
	JMenuItem sup;
	JMenu counts;
	JMenuItem bd;
	JMenuItem bh;
	public void menuItems()
	{
		cSheet = new JMenuItem("COUNT SHEET");
		cSheet.addActionListener(this);
		cSheet.setPreferredSize(new Dimension(64,20));
		menu.add(cSheet);
		
		reset = new JMenuItem("RESET");
		reset.addActionListener(this);
		reset.setPreferredSize(new Dimension(4,20));
	
		menu.add(reset);	
		
		
		counts = new JMenu("Counts");
		counts.setPreferredSize(new Dimension(64,20));
		
		bh = new JMenuItem("Recover LAST HOUR COUNTS");
		bh.addActionListener(this);
		counts.add(bh);
		
		bd = new JMenuItem("Recover LAST DAY COUNTS");
		bd.addActionListener(this);
		counts.add(bd);
		
		menu.add(counts);
		
		
		set = new JMenu();
		set.setPreferredSize(new Dimension(42,20));
		set.setIcon(setIcon);
		
		cBh = new JMenuItem("Change START HOUR");
		cBh.addActionListener(this);
		set.add(cBh);
		
		defRes = new JMenuItem("Restore Default Settings");
		defRes.addActionListener(this);
		set.add(defRes);
		
		sup = new JMenuItem("ABOUT");
		sup.addActionListener(this);
		set.add(sup);
		menu.add(set);
	
	}
	
	
	//TODO hour sheet window
	private class HourCountSheet extends JFrame
	{
		private static final long serialVersionUID = 2516356639512566406L;

		JTextArea txp = new JTextArea();
		JScrollPane mp = new JScrollPane(txp,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

		RandomAccessFile hrf;
		RandomAccessFile cR;
		
		HourCountSheet()
		{
			mp.setPreferredSize(new Dimension(505,555));
			
			txp.setEditable(false);
			txp.setFont(new Font("SansSerif",Font.PLAIN,23));
			
			this.add(mp);
			
			this.setSize(510,560);
			this.setResizable(true);
			this.setTitle("BCountUp -Hourly Count Sheet");
			this.setLocationRelativeTo(null);
			this.setIconImage(sheetLogo.getImage());
			this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		}
		
		public void view()
		{
			this.setVisible(true);
		}
		
		public void read()
		{
			try{
				
				hrf = new RandomAccessFile(Window.countSheet,"rw");
				cR = new RandomAccessFile(Window.hourCountSheet,"rw");
				
				int tpg;
				List<String> counts = new ArrayList<String>();
				List<String> hours = new ArrayList<String>();
				
				hrf.seek(0);
				String tpCs = "";
				while((tpg=hrf.read())!=-1)
				{
					tpCs+=(char)tpg;
				}
				String tpCAr[] = tpCs.split(",");
				for(String h:tpCAr)
				{
					counts.add(h);
				}
				
				int rk;
				cR.seek(0);
				String tpHs = "";
				while((rk=cR.read())!=-1)
				{
					tpHs+=(char)rk;
				}
				String tpHAr[] = tpHs.split(",");
				for(String m: tpHAr)
				{
					hours.add(m);
				}
				String mainCont = "\nTOTAL: "+total+"\n";
				for(int k=0;k<hours.size();k++)
				{
						String cont = "";
						if((hours.get(k)).equals("1")){
								cont+="1am-";
								cont+="2am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("2")){
								cont+="2am-";
								cont+="3am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("3")){
								cont+="3am-";
								cont+="4am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("4")){
								cont+="4am-";
								cont+="5am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("5")){
								cont+="5am-";
								cont+="6am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("6")){
								cont+="6am-";
								cont+="7am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("7")){
								cont+="7am-";
								cont+="8am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("8")){
								cont+="8am-";
								cont+="9am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("9")){
								cont+="9am-";
								cont+="10am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("10")){
								cont+="10am-";
								cont+="11am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("11")){
								cont+="11am-";
								cont+="12pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("12")){
								cont+="12pm-";
								cont+="1pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("13")){
								cont+="1pm-";
								cont+="2pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("14")){
								cont+="2pm-";
								cont+="3pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("15")){
								cont+="3pm-";
								cont+="4pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("16")){
								cont+="4pm-";
								cont+="5pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("17")){
								cont+="5pm-";
								cont+="6pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("18")){
								cont+="6pm-";
								cont+="7pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("19")){
								cont+="7pm-";
								cont+="8pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("20")){
								cont+="8pm-";
								cont+="9pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("21")){
								cont+="9pm-";
								cont+="10pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("22")){
								cont+="10pm-";
								cont+="11pm: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("23")){
								cont+="11pm-";
								cont+="12am: ";
								cont+=counts.get(k);
						}else if((hours.get(k)).equals("24")){
								cont+="12am-";
								cont+="1am: ";
								cont+=counts.get(k);						
						}
						mainCont+=("\n"+cont);
				}
				txp.setText(mainCont);
				
			}catch(Exception hrr){}
			finally{
				try{
					hrf.close();
				}catch(Exception gr) {}
			}
		}
		
	}
	
	
	//TODO settings window
		private class SettingsWindow implements ActionListener
		{

			JLabel tit = new JLabel("Select START HOUR:");
			JDialog mainWin;
			
   String times[] = new String[]{"1 am","2 am","3 am","4 am","5 am","6 am","7 am","8 am","9 am","10 am","11 am","12 pm noon","1 pm","2 pm","3 pm","4 pm","5 pm","6 pm","7 pm","8 pm","9 pm","10 pm","11 pm","12 am midnight"};
			JComboBox<String> timeList = new JComboBox<String>(times);
			
			JButton close = new JButton("Close");
			JButton okay = new JButton("OK");
			
			SettingsWindow(JFrame parent)
			{
				mainWin = new JDialog(parent,Dialog.ModalityType.APPLICATION_MODAL);


				timeList.setPreferredSize(new Dimension(380,24));
				timeList.setSelectedIndex(8);
				
				close.addActionListener(this);
				okay.addActionListener(this);
				
				mainWin.add(tit);
				mainWin.add(timeList);
				mainWin.add(close);
				mainWin.add(okay);
				
				mainWin.setSize(420,310);
				mainWin.setResizable(false);
				mainWin.setLayout(new FlowLayout());
				mainWin.setLocationRelativeTo(null);
				mainWin.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
				mainWin.setVisible(true);
			}

			@Override
			public void actionPerformed(ActionEvent eer) {
				if(eer.getSource()==close)
				{
					mainWin.dispose();
				}
				else if(eer.getSource()==okay)
				{
					int tpTime = Integer.parseInt((((String) timeList.getSelectedItem()).split(" "))[0]);
					String tpP = (((String) timeList.getSelectedItem()).split(" "))[1];
					
			
						if(tpTime==1 && tpP.equals("pm"))
						{
							tpTime=13;
						}
						else if(tpTime==2 && tpP.equals("pm"))
						{
							tpTime=14;
						}
						else if(tpTime==3 && tpP.equals("pm"))
						{
							tpTime=15;
						}
						else if(tpTime==4 && tpP.equals("pm"))
						{
							tpTime=16;
						}
						else if(tpTime==5 && tpP.equals("pm"))
						{
							tpTime=17;
						}
						else if(tpTime==6 && tpP.equals("pm"))
						{
							tpTime=18;
						}
						else if(tpTime==7 && tpP.equals("pm"))
						{
							tpTime=19;
						}
						else if(tpTime==8 && tpP.equals("pm"))
						{
							tpTime=20;
						}
						else if(tpTime==9 && tpP.equals("pm"))
						{
							tpTime=21;
						}
						else if(tpTime==10 && tpP.equals("pm"))
						{
							tpTime=22;
						}
						else if(tpTime==11 && tpP.equals("pm"))
						{
							tpTime=23;
						}
						else if(tpTime==12 && tpP.equals("am"))
						{
							tpTime=24;
						}
					
					
					beginHour = tpTime;
					JOptionPane.showMessageDialog(null,"This changed time will be visible the next time you RESET the counter"/*,"BCountUp- Start Hour Changed"*/);
				
					try{
						
						PrintWriter pw = new PrintWriter(new FileWriter(Window.settingsFile));
						pw.flush();
						pw.close();
						
						settingsR = new RandomAccessFile(Window.settingsFile,"rw");
						settingsR.writeBytes(String.valueOf(beginHour));
					}catch(Exception tr) {}
					finally{
						try{
							settingsR.close();
							mainWin.dispose();
						}catch(Exception er) {}
					}
				}	
			}
		}
		
	
	
	//TODO read method
	public void read()
	{
		try
		{
			PrintWriter pw;
			
			
			
			//reading the two files and storing data
			raf = new RandomAccessFile(Window.countSheet,"rw");
			hourR = new RandomAccessFile(Window.hourCountSheet,"rw");
			settingsR = new RandomAccessFile(Window.settingsFile,"rw");
			
				//checking if data present
				int tp1;
				int tp2;
				
				//reading settings
				if((settingsR.read())==-1)
				{
					
					pw = new PrintWriter(new FileWriter(Window.settingsFile));
					pw.flush();
					pw.close();
					
					settingsR.seek(0);
					
					settingsR.write("9".getBytes("UTF-8"));
					beginHour = 9;
					
				}
				else{
					settingsR.seek(0);
					
					int tBH;
					String tSBH = "";
					while((tBH=settingsR.read())!=-1)
					{
						tSBH+=(char)tBH;
					}
					beginHour = Integer.parseInt(tSBH);
				}
				
				String tc = "";
				String tH = "";	
				
				//reading hour and count
				if(((tp1=raf.read())==-1) || (((tp2=hourR.read()))==-1))
				{
					pw = new PrintWriter(new FileWriter(Window.countSheet));
					pw.flush();
					pw.close();
					
					pw = new PrintWriter(new FileWriter(Window.hourCountSheet));
					pw.flush();
					pw.close();
					
					raf.seek(0);
					hourR.seek(0);
					raf.write("0".getBytes("UTF-8"));
					hourR.write(String.valueOf(beginHour).getBytes("UTF-8"));
					
					countList = new ArrayList<Integer>();
					countList.add(0);
					hourList = new ArrayList<String>();
					hourList.add(String.valueOf(beginHour));
					
					hourC=countList.get(0);
					total=0;
					tot.setText("TOTAL: "+total);
					cTxt.setText(String.valueOf(hourC));
			
				}else
				{
					raf.seek(0);
					while((tp1=raf.read())!=-1)
					{
						tc+=(char)tp1;
					}
					
					hourR.seek(0);
					while((tp2=hourR.read())!=-1)
					{
						tH+=(char)tp2;
					}
					
					String tr1[] = tc.split(",");
					String tr2[] = tH.split(",");
					
					if(tr1.length==tr2.length)
					{
						countList = new ArrayList<Integer>();
						hourList = new ArrayList<String>();
						
						for(String i: tr1)
							countList.add((Integer)(Integer.parseInt(i)));
						for(String k: tr2)
							hourList.add(k);
						
						total=0;
						for(int s:countList)
						{
							total+=s;
						}
						tot.setText("TOTAL: "+total);

						hourC=countList.get(countList.size()-1);
						cTxt.setText(String.valueOf(hourC));
						
					}else{
						pw = new PrintWriter(new FileWriter(Window.countSheet));
						pw.flush();
						pw.close();
						
						pw = new PrintWriter(new FileWriter(Window.hourCountSheet));
						pw.flush();
						pw.close();
						
						raf.seek(0);
						hourR.seek(0);
						raf.write("0".getBytes("UTF-8"));
						hourR.write(String.valueOf(beginHour).getBytes("UTF-8"));
						
						hourC=0;
						total=0;
						tot.setText("TOTAL: "+total);
						cTxt.setText(String.valueOf(hourC));
						countList = new ArrayList<Integer>();
						countList.add(0);
						hourList = new ArrayList<String>();
						hourList.add(String.valueOf(beginHour));
					}
				}

				
				//backing-up counts
				cb = new RandomAccessFile(Window.backUpCounts,"rw");
				ch = new RandomAccessFile(Window.countSheet,"rw");
				@SuppressWarnings("unused")
				int cbInt;
				@SuppressWarnings("unused")
				int chInt;
				if(((cbInt=cb.read())==-1) || ((chInt=ch.read())==-1) )
				{
					bd.setEnabled(false);
				}else{
					bd.setEnabled(true);
				}
				cb.close();
				ch.close();

			
		}catch(Exception e) {}
		finally{
			try{
				raf.close();
				hourR.close();
				settingsR.close();
				
				if(hourList.size()>1)
				{
					bh.setEnabled(true);
				}else{
					bh.setEnabled(false);
				}
				
			}catch(Exception re) {}
		}
	}
	
	
	//TODO write method
	public void write()
	{
		PrintWriter pw;
		
		try{

			pw = new PrintWriter(new FileWriter(Window.countSheet));
			pw.flush();
			pw.close();
			
			pw = new PrintWriter(new FileWriter(Window.hourCountSheet));
			pw.flush();
			pw.close();
			
			pw = new PrintWriter(new FileWriter(Window.settingsFile));
			pw.flush();
			pw.close();
			
			raf = new RandomAccessFile(Window.countSheet,"rw");
			hourR = new RandomAccessFile(Window.hourCountSheet,"rw");
			settingsR = new RandomAccessFile(Window.settingsFile,"rw");
			raf.seek(0);
			hourR.seek(0);
			settingsR.seek(0);
			
			
			String tCTxt="";
			String tHTxt="";
			
			for(int i=0;i<countList.size();i++)
			{
				if(i==countList.size()-1)
				{	
					tCTxt+=countList.get(i);
				}else{
					tCTxt+=countList.get(i)+",";
				}
			}
			for(int j=0;j<hourList.size();j++)
			{
				if(j==hourList.size()-1)
				{
					tHTxt+=hourList.get(j);
				}else{
					tHTxt+=hourList.get(j)+",";
				}
			}
			
			
			raf.write(tCTxt.getBytes("UTF-8"));
			hourR.write(tHTxt.getBytes("UTF-8"));
			settingsR.write(String.valueOf(beginHour).getBytes("UTF-8"));
		}catch(Exception ex){}
		finally{
			try {
				hourR.close();
				raf.close();
				settingsR.close();
			} catch (IOException e) {}
		}
	
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		//TODO Action performed method
		if(e.getSource()==reset)
		{
			int res = JOptionPane.showConfirmDialog(this,"Do you really wish to RESET?","BCountUp -COUNT RESET Confirmation",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
			
		if(res==JOptionPane.YES_OPTION){
			PrintWriter pd;
			
			try{
				
				//backing-up counts
				cb = new RandomAccessFile(Window.backUpCounts,"rw");
				raf = new RandomAccessFile(Window.countSheet,"rw");
				int cbInt;
				String cbS = "";
				while((cbInt=raf.read())!=-1)
				{
					cbS+=(char)cbInt;
				}
				cb.write(cbS.getBytes("UTF-8"));
				cb.close();
				
				//backing-up hours
				ch = new RandomAccessFile(Window.backUpHour,"rw");
				hourR = new RandomAccessFile(Window.hourCountSheet,"rw");
				int chInt;
				String chS = "";
				while((chInt=hourR.read())!=-1)
				{
					chS+=(char)chInt;
				}
				ch.write(chS.getBytes("UTF-8"));
				ch.close();
				
				pd = new PrintWriter(new FileWriter(Window.countSheet));
				pd.flush();
				pd.close();
				
				pd = new PrintWriter(new FileWriter(Window.hourCountSheet));
				pd.flush();
				pd.close();
					
				countList.clear();
				hourList.clear();
				
				this.read();
				
				countsheet.read();
				
				
			}catch(Exception y) {}
		}
		}
		else if(e.getSource()==cSheet)
		{
			countsheet.view();
			countsheet.read();
		}
		else if(e.getSource()==cBh)
		{
			new SettingsWindow(this);
		}
		else if(e.getSource()==defRes)
		{
			PrintWriter pd;
			
			try{
				
				pd = new PrintWriter(new FileWriter(Window.countSheet));
				pd.flush();
				pd.close();
				
				pd = new PrintWriter(new FileWriter(Window.hourCountSheet));
				pd.flush();
				pd.close();
				
				pd = new PrintWriter(new FileWriter(Window.settingsFile));
				pd.flush();
				pd.close();
					
				countList.clear();
				hourList.clear();
				beginHour=9;
				
				this.read();
				countsheet.read();
			}catch(Exception y) {}
		}
		else if(e.getSource()==cpT)
		{
			cplus.setEnabled(false);
			if(cpInt==0)
			{
				int tInt = countList.get(countList.size()-1);
				++tInt;
				
				countList.remove(countList.size()-1);
				countList.add((Integer)tInt);

				this.write();
				this.read();
				
				countsheet.read();
			}
			
			++cpInt;
			if(cpInt==80)
			{
				cplus.setEnabled(true);
				cpInt=0;
				cpT.stop();
			}
		}
		else if(e.getSource()==cmT)
		{
			cmin.setEnabled(false);
			if(cmInt==0)
			{
				
				int tInt = countList.get(countList.size()-1);
				if((tInt-1)!=-1){
					--tInt;
				}
				
				countList.remove(countList.size()-1);
				countList.add((Integer)tInt);

				this.write();
				this.read();
				
				countsheet.read();
			}
			++cmInt;
			if(cmInt==80)
			{
				cmin.setEnabled(true);
				cmInt=0;
				cmT.stop();
			}
		}
		else if(e.getSource()==nhT)
		{
			nH.setEnabled(false);
			if(nhInt==0)
			{
				int tempH = Integer.parseInt(hourList.get(hourList.size()-1));
				if((tempH+1)!=25){
					++tempH;
				}else{
					tempH=1;
				}
				hourList.add(String.valueOf(tempH));
				
				countList.add((Integer)0);
				
				this.write();
				this.read();
				
				countsheet.read();
			}
			++nhInt;
			if(nhInt==80)
			{
				nH.setEnabled(true);
				nhInt=0;
				nhT.stop();
			}
		}
		else if(e.getSource()==bd)
		{
			int res = JOptionPane.showConfirmDialog(this,"Do you really wish to RECOVER LAST DAY COUNTS? \n You will loose your today's counts","BCountUp -Recover Day Confirmation",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
		
		if(res==JOptionPane.YES_OPTION){
			try{
				String tc = "";
				String tH = "";	
				int tp1;
				int tp2;
				
				cb = new RandomAccessFile(Window.backUpCounts,"rw");
				ch = new RandomAccessFile(Window.backUpHour,"rw");
				
				//reading hour and count
				if(((tp1=cb.read())==-1) || (((tp2=ch.read()))==-1))
				{
					JOptionPane.showMessageDialog(this,"Could not recover counts!");
				}else
				{
					cb.seek(0);
					while((tp1=cb.read())!=-1)
					{
						tc+=(char)tp1;
					}
					
					ch.seek(0);
					while((tp2=ch.read())!=-1)
					{
						tH+=(char)tp2;
					}
					
					String tr1[] = tc.split(",");
					String tr2[] = tH.split(",");
					
					if(tr1.length==tr2.length)
					{
						countList = new ArrayList<Integer>();
						hourList = new ArrayList<String>();
						
						for(String i: tr1)
							countList.add((Integer)(Integer.parseInt(i)));
						for(String k: tr2)
							hourList.add(k);
						
						total=0;
						for(int s:countList)
						{
							total+=s;
						}
						tot.setText("TOTAL: "+total);

						hourC=countList.get(countList.size()-1);
						cTxt.setText(String.valueOf(hourC));
						
					}else{
						
						JOptionPane.showMessageDialog(this, "Could not recover counts");
					}
				}

			this.write();
			this.read();
			countsheet.read();
			
		}catch(Exception ey) {}
		finally{
			try{
				cb.close();
				ch.close();
			}catch(Exception re) {}
		}
	}
		
	}
		else if(e.getSource()==bh)
		{
			int res = JOptionPane.showConfirmDialog(this,"Do you really wish to RECOVER LAST HOUR COUNTS? \n Your this hor counts will get added to the last hour","BCountUp -Recover Hour Confirmation",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
			if(res==JOptionPane.YES_OPTION){
				
				int lc = (int)(countList.get(countList.size()-1));
				
				countList.remove(countList.size()-1);
				int lc2 = countList.get(countList.size()-1)+lc;
				countList.remove(countList.size()-1);
				countList.add(lc2);
				
				hourList.remove(hourList.size()-1);
				
				this.write();
				this.read();
				countsheet.read(); 
			}

		}
		else if(e.getSource()==sup)
		{
			new SupWin();
		}
	}
	
	private class SupWin extends JFrame{
		private static final long serialVersionUID = 5544901370803012713L;
		private ImageIcon logo = new ImageIcon(ClassLoader.getSystemResource("creatorLOGO.png"));
		private ImageIcon yTo = new ImageIcon(ClassLoader.getSystemResource("youtube.png"));
		private ImageIcon low = new ImageIcon(ClassLoader.getSystemResource("logo.png"));
		private JLabel yt;
		public SupWin() {
			
			JLabel tit = new JLabel("<html><body><div style=\"font-size:20px;\" align=\"center\">ABOUT</div><hr>"
					+ "<p align=\"center\" style = \"font-size:12px;font-family:SansSerif;font-weight:light;\">"
					+ "<b>Contact</b> the creator for any queries. <br><b>Support</b> the creator by subscribing to his channel!"
					+ "</p>"
					+ "</body></html>");
			Font o = new Font("Monospaced",Font.BOLD,35);
			tit.setFont(o);
			
			
			JButton link = new JButton();
			link.setBackground(new Color(0xF9F9F9));
			link.setFocusPainted(false);
		    link.setRolloverEnabled(true);
			link.setLayout(null);
			
			link.setPreferredSize(new Dimension(340,150));
			Border bord = BorderFactory.createBevelBorder(BevelBorder.RAISED, new Color(0xcfcccc),
					new Color(0xa6a6a6), new Color(0x858585),
					new Color(0x696969));
			link.setBorder(bord);
			link.addActionListener(opL -> {
				try {
				java.awt.Desktop.getDesktop().browse(java.net.URI.create("https://www.youtube.com/channel/UCqM6gIFdBywlhL0ab77eN5w"));
				}catch(Exception except) {}
			});
			
			JLabel nam = new JLabel("<html><body><font size=\"5\">BHAVESH#1 Games</font></body></html>");
			nam.setIcon(logo);
			nam.setBounds(25,15,300,110);
			
			yt  = new JLabel("<html><body><font size=\"4\" face=\"Century-Gothic\">YouTube</font></body></html>");
			yt.setIcon(yTo);
			
			JLabel note = new JLabel("*YOU CAN CLICK IT!*");
			
			this.add(tit);
			link.add(nam);
			yt.setBounds(140,39,100,24);
			link.add(yt);
			
			JPanel con = new JPanel(new FlowLayout(FlowLayout.CENTER,15,2));
			con.setPreferredSize(new Dimension(350,180));
			con.add(link);
			con.add(note);
			
			this.add(con);
			
			
			JPanel am = new JPanel(new FlowLayout(FlowLayout.CENTER,15,2));
			JLabel list = new JLabel(""
					+ "<html><body>"
					+ "<font size=\"5\"><center>About BCountUp</center></font><hr>"
					+ "<font size=\"4\">"
					+ "<b>Devloped by:</b> Bhaveshsingh Pawar<br>"
					+ "<b>Build-in:</b> JAVA JDK8<br>"
					+ "<b>VERSION:</b> 1.0.2"
					+ "</font>"
					+ "</body></html>");
			am.add(list);
			this.add(am);
			this.setSize(800,400);
			this.setLayout(new FlowLayout(FlowLayout.CENTER,50,10));
			this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			this.setTitle("BCountUp -ABOUT");
			this.setResizable(false);
			this.setIconImage(low.getImage());
			this.setLocationRelativeTo(null);
			this.getContentPane().setBackground(Color.white);
			this.setVisible(true);
		}

	}

	
}




