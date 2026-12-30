def processLog = "Executing scheduler at " + now() + "\n"
def totalRecords = 0
def successfulRecords = 0
def failedRecords = 0
def skippedRecords = 0
try
{
  def qbVO = newView("IntegrationQueue_c")
  qbVO.appendViewCriteria("SubscriptionStatus_c = 'Pending' or SubscriptionStatus_c = 'Errored'")
  qbVO.executeQuery()

  def ibaVO = newView("CseAsset")
  addBindVariable(ibaVO, 'serialNum')
  ibaVO.appendViewCriteria("SerialNumberInputTrans = :serialNum")

  def orgVO = newView("OrganizationProfile")
  addBindVariable(orgVO, 'm2mNumber')
  addBindVariable(orgVO, 'storeNumber')
  orgVO.appendViewCriteria("Store_c = :storeNumber and CustomerAccount_c = :m2mNumber")
  try
  {
    while(qbVO.hasNext())
    {
      def recordLog = ""
      def currQB = qbVO.next()
      totalRecords++
      processLog = processLog + "Found record with name " + currQB.RecordName + "\n"
      recordLog = recordLog + "Running function at " + now() + "\n"

      def serialNumber = currQB.SerialNumber_c
      def primaryPartyId
      def billToSiteUseId
      def shiptoPartyId
      def shiptoPartySiteId

      if(serialNumber != null && serialNumber != "")
      {
        //get the asset information
        processLog = processLog + "Serial number: " + serialNumber + "\n"
        recordLog = recordLog + "Serial number: " + serialNumber + "\n"
        setBindVariable(ibaVO, 'serialNum', serialNumber)
        ibaVO.executeQuery()

        if(ibaVO.first() != null)
        {
          processLog = processLog + "Asset found with serial number: " + ibaVO.first().SerialNumberInputTrans + " and Asset Id: " + ibaVO.first().AssetId + ".Looking for the account.\n"
          recordLog = recordLog + "Asset found with serial number: " + ibaVO.first().SerialNumberInputTrans + " and Asset Id: " + ibaVO.first().AssetId + ".Looking for the account.\n"

          setBindVariable(orgVO, 'storeNumber', currQB.StoreNumber_c)
          setBindVariable(orgVO, 'm2mNumber', currQB.BillToCustomer_c)

          orgVO.executeQuery()

          def rowCount = orgVO.getEstimatedRowCount()
          if(rowCount == 0)
          {
            //no account found, skip this record
            processLog = processLog + "No account found with the combination of Store #: " + currQB.StoreNumber_c + " and M2M Account #: " + currQB.BillToCustomer_c + ". Skipping this record.\n"
            recordLog = recordLog + "No account found with the combination of Store #: " + currQB.StoreNumber_c + " and M2M Account #: " + currQB.BillToCustomer_c + ". Skipping this record.\n"

            skippedRecords++
            currQB.SubscriptionStatus_c = "Errored"
            currQB.Logs_c = recordLog.toString()
            continue
          }
          else if(rowCount > 1)
          {
            //more than one account found, skip this record
            processLog = processLog + "More than one account found with the combination of Store #: " + currQB.StoreNumber_c + " and M2M Account #: " + currQB.BillToCustomer_c + ". Skipping this record.\n"
            recordLog = recordLog + "More than one account found with the combination of Store #: " + currQB.StoreNumber_c + " and M2M Account #: " + currQB.BillToCustomer_c + ". Skipping this record.\n"

            skippedRecords++
            currQB.SubscriptionStatus_c = "Errored"
            currQB.Logs_c = recordLog.toString()
            continue
          }
          else if(orgVO.first() != null)
          {
            //exactly one account found, process further
            def orgData = orgVO.first()
            processLog = processLog + "Account found with the name " + orgData.OrganizationName + " and PartyId : " + orgData.PartyId + ". Looking up for address IDs.\n"
            recordLog = recordLog + "Account found with the name " + orgData.OrganizationName + " and PartyId : " + orgData.PartyId + ". Looking up for address IDs.\n"

            primaryPartyId = orgData.PartyId
            def addresses = orgData.PartySite

            if(addresses.count("AddressNumber") == 0)
            {
              processLog = processLog + "No address found for this account. Skipping this record.\n"
              recordLog = recordLog + "No address found for this account. Skipping this record.\n"
              currQB.SubscriptionStatus_c = "Errored"
              currQB.Logs_c = recordLog.toString()
              continue
            }
            else
            {
              while(addresses.hasNext())
              {
                def currAddress = addresses.next()
                processLog = processLog + "Address found with address number " + currAddress.PartySiteNumber + ". Getting the IDs\n"
                recordLog = recordLog + "Address found with address number " + currAddress.PartySiteNumber + ". Getting the IDs\n"
              }            
            }
          }
        }
        else
        {
          //no asset found, skip this record
          processLog = processLog + "No asset found for this serial number. Skipping this record.\n"
          recordLog = recordLog + "No asset found for this serial number. Skipping this record.\n"
          skippedRecords++
          currQB.SubscriptionStatus_c = "Errored"
          currQB.Logs_c = recordLog.toString()
          continue
        }
      }
      else
      {
        processLog = processLog + "No serial number found for this record. Moving on\n."
        recordLog = recordLog + "No serial number found for this record. Not creating subscription."
        skippedRecords++
        currQB.SubscriptionStatus_c = "Errored"
        currQB.Logs_c = recordLog.toString()
        continue
      }
    }
  }
  catch(Exception e)
  {
    processLog = processLog + "Got an error: " + e.getMessage() + "\n\nMoving to next record."
    continue
  }
}
catch(Exception e)
{
  processLog = processLog + "Got an error: " + e.getMessage() + "\n\nMoving to next record."
}
return "Function execution completed on " + now() + "\nBelow is the count:\nRecords Found = " + totalRecords + "\nSuccessful Records: " + successfulRecords + "\nFailed Records: " + failedRecords + "\nSkipped Records: " + skippedRecords + "\nProcess Logs:\n" + processLog
