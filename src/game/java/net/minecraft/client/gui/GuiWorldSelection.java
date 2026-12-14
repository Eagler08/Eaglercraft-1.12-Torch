package net.minecraft.client.gui;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import java.io.IOException;
import javax.annotation.Nullable;

import net.lax1dude.eaglercraft.EagRuntime;
import net.lax1dude.eaglercraft.sp.SingleplayerServerController;
import net.lax1dude.eaglercraft.sp.gui.GuiScreenCreateWorldSelection;
import net.lax1dude.eaglercraft.sp.gui.GuiScreenIntegratedServerBusy;
import net.lax1dude.eaglercraft.sp.ipc.IPCPacket05RequestData;
import net.minecraft.client.resources.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiWorldSelection extends GuiScreen {
	private static final Logger LOGGER = LogManager.getLogger();

	/** The screen to return to when this closes (always Main Menu). */
	protected GuiScreen prevScreen;
	protected String title = "Select world";

	/**
	 * Tooltip displayed a world whose version is different from this client's
	 */
	private String worldVersTooltip;
	private GuiButton deleteButton;
	private GuiButton selectButton;
	private GuiButton renameButton;
	private GuiButton copyButton;
	private GuiButton exportEPKButton;
	private GuiButton exportZIPButton;
	private GuiListWorldSelection selectionList;

	public GuiWorldSelection(GuiScreen screenIn) {
		this.prevScreen = screenIn;
	}

	/**
	 * Adds the buttons (and other controls) to the screen in question. Called when
	 * the GUI is displayed and when the window resizes, the buttonList is cleared
	 * beforehand.
	 */
	public void initGui() {
		this.title = I18n.format("selectWorld.title");
		this.selectionList = new GuiListWorldSelection(this, this.mc, this.width, this.height, 32, this.height - 88,
				36);
		this.postInit();
	}

	/**
	 * Handles mouse input.
	 */
	public void handleMouseInput() throws IOException {
		super.handleMouseInput();
		this.selectionList.handleMouseInput();
	}

	public void postInit() {
		this.selectButton = this.addButton(
				new GuiButton(1, this.width / 2 - 154, this.height - 52, 150, 20, I18n.format("selectWorld.select")));
		this.addButton(
				new GuiButton(3, this.width / 2 + 4, this.height - 52, 150, 20, I18n.format("selectWorld.create")));
		this.renameButton = this.addButton(
				new GuiButton(4, this.width / 2 - 154, this.height - 28, 72, 20, I18n.format("selectWorld.edit")));
		this.deleteButton = this.addButton(
				new GuiButton(2, this.width / 2 - 76, this.height - 28, 72, 20, I18n.format("selectWorld.delete")));
		this.copyButton = this.addButton(
				new GuiButton(5, this.width / 2 + 4, this.height - 28, 72, 20, I18n.format("selectWorld.recreate")));
		this.exportEPKButton = this.addButton(
				new GuiButton(6, this.width / 2 - 112, this.height - 76, 108, 20, "Export EPK"));
		this.exportZIPButton = this.addButton(
				new GuiButton(7, this.width / 2 + 4, this.height - 76, 108, 20, "Export Vanilla ZIP"));
		this.addButton(new GuiButton(0, this.width / 2 + 82, this.height - 28, 72, 20, I18n.format("gui.cancel")));
		this.selectButton.enabled = false;
		this.deleteButton.enabled = false;
		this.renameButton.enabled = false;
		this.copyButton.enabled = false;
		this.exportEPKButton.enabled = false;
		this.exportZIPButton.enabled = false;
	}

	/**
	 * Called by the controls from the buttonList when activated. (Mouse pressed for
	 * buttons)
	 */
	protected void actionPerformed(GuiButton button) throws IOException {
		if (button.enabled) {
			GuiListWorldSelectionEntry guilistworldselectionentry = this.selectionList.getSelectedWorld();

			if (button.id == 2) {
				if (guilistworldselectionentry != null) {
					guilistworldselectionentry.deleteWorld();
				}
			} else if (button.id == 1) {
				if (guilistworldselectionentry != null) {
					guilistworldselectionentry.joinWorld();
				}
			} else if (button.id == 3) {
				this.mc.displayGuiScreen(new GuiScreenCreateWorldSelection(this));
			} else if (button.id == 4) {
				if (guilistworldselectionentry != null) {
					guilistworldselectionentry.editWorld();
				}
			} else if (button.id == 0) {
				this.mc.displayGuiScreen(this.prevScreen);
			} else if (button.id == 5 && guilistworldselectionentry != null) {
				guilistworldselectionentry.recreateWorld();
			} else if ((button.id == 6 || button.id == 7) && guilistworldselectionentry != null) {
				final String worldName = guilistworldselectionentry.getWorldFileName();
				final boolean epk = button.id == 6;
				SingleplayerServerController.exportWorld(worldName, epk
						? IPCPacket05RequestData.REQUEST_LEVEL_EAG : IPCPacket05RequestData.REQUEST_LEVEL_MCA);
				this.mc.displayGuiScreen(new GuiScreenIntegratedServerBusy(this,
						"singleplayer.busy.exporting." + (epk ? "1" : "2"), "singleplayer.failed.exporting",
						() -> {
							byte[] data = SingleplayerServerController.getExportResponse();
							if (data == null) return false;
							String safeName = worldName.replaceAll("[\\/:*?\"<>|]", "_");
							EagRuntime.downloadFileWithName(safeName + (epk ? ".epk" : ".zip"), data);
							return true;
						}));
			}
		}
	}

	/**
	 * Draws the screen and all the components in it.
	 */
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		this.worldVersTooltip = null;
		this.selectionList.drawScreen(mouseX, mouseY, partialTicks);
		this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 20, 16777215);
		super.drawScreen(mouseX, mouseY, partialTicks);

		if (this.worldVersTooltip != null) {
			this.drawHoveringText(Lists.newArrayList(Splitter.on("\n").split(this.worldVersTooltip)), mouseX, mouseY);
		}
	}

	/**
	 * Called when the mouse is clicked. Args : mouseX, mouseY, clickedButton
	 */
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
		super.mouseClicked(mouseX, mouseY, mouseButton);
		this.selectionList.mouseClicked(mouseX, mouseY, mouseButton);
	}

	/**
	 * Called when a mouse button is released.
	 */
	protected void mouseReleased(int mouseX, int mouseY, int state) {
		super.mouseReleased(mouseX, mouseY, state);
		this.selectionList.mouseReleased(mouseX, mouseY, state);
	}

	/**
	 * Called back by selectionList when we call its drawScreen method, from ours.
	 */
	public void setVersionTooltip(String p_184861_1_) {
		this.worldVersTooltip = p_184861_1_;
	}

	public void selectWorld(@Nullable GuiListWorldSelectionEntry entry) {
		boolean flag = entry != null;
		this.selectButton.enabled = flag;
		this.deleteButton.enabled = flag;
		this.renameButton.enabled = flag;
		this.copyButton.enabled = flag;
		this.exportEPKButton.enabled = flag;
		this.exportZIPButton.enabled = flag;
	}
}
